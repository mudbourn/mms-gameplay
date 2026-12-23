package info.mudbourn.mmsgameplay.whistle;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.nautilus.AbstractNautilus;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public final class MountCalls {

    private static final double NEAR_DISTANCE = 8.0;

    private static final int AHEAD_ANGLE = 45;

    private static final int ANGLE_STEP = 15;

    private static final double AHEAD_COSINE = Math.cos(Math.toRadians(AHEAD_ANGLE + ANGLE_STEP));

    private static final int PLACE_RANGE = 5;

    private static final int[] PLACE_HEIGHTS = {0, 1, -1, 2, -2};

    private static final int LOAD_TIMEOUT = 200;

    private static final int MISSING_AFTER = 20;

    private static final List<Pending> PENDING = new ArrayList<>();

    private MountCalls() {}

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(MountCalls::tick);

        ServerLifecycleEvents.SERVER_STOPPED.register(server -> PENDING.clear());
    }

    public static List<MountList.Mount> list(ServerPlayer player) {
        MinecraftServer server = player.level().getServer();
        Map<UUID, MountList.Mount> mounts = new HashMap<>();

        MountRecords.get(server).ownedBy(player.getUUID()).forEach((id, record) -> {
            boolean near = record.dimension().equals(player.level().dimension());

            mounts.put(
                id,
                new MountList.Mount(
                    id,
                    record.name(),
                    record.type(),
                    near ? MountList.State.READY : MountList.State.AWAY,
                    near ? (int) Math.sqrt(player.blockPosition().distSqr(record.pos())) : 0
                )
            );
        });

        for (Mob mob : loadedMounts(player)) {
            mounts.put(
                mob.getUUID(),
                new MountList.Mount(
                    mob.getUUID(),
                    mob.getName().getString(),
                    Optional.of(EntityType.getKey(mob.getType())),
                    state(mob, player),
                    mob.level() == player.level() ? (int) mob.distanceTo(player) : 0
                )
            );
        }

        return mounts.values()
            .stream()
            .sorted(Comparator
                .comparing(MountList.Mount::state)
                .thenComparing(
                    MountList.Mount::name,
                    String.CASE_INSENSITIVE_ORDER
                ))
            .toList();
    }

    public static void call(ServerPlayer player, ItemStack whistle, @Nullable UUID only) {
        WhistleBlow blow = new WhistleBlow(whistle);
        MinecraftServer server = player.level().getServer();
        List<Mob> loaded = new ArrayList<>();
        Set<UUID> seen = new HashSet<>();
        boolean away = false;

        for (Mob mob : loadedMounts(player)) {
            if (only != null && !only.equals(mob.getUUID())) {
                continue;
            }

            seen.add(mob.getUUID());

            if (mob.level() == player.level()) {
                loaded.add(mob);
            } else {
                away = true;
            }
        }

        boolean called = false;
        boolean blocked = false;

        for (Mob mount : loaded) {
            if (isHere(mount, player) || isRidden(mount)) {
                continue;
            }

            if (bring(mount, player, blow)) {
                called = true;
            } else {
                blocked = true;
            }
        }

        for (Map.Entry<UUID, MountRecords.Entry> record : MountRecords.get(server).ownedBy(player.getUUID()).entrySet()) {
            boolean wanted = only == null || only.equals(record.getKey());
            if (!wanted || !seen.add(record.getKey())) {
                continue;
            }

            if (!record.getValue().dimension().equals(player.level().dimension())) {
                away = true;
                continue;
            }

            called |= load(
                record.getKey(),
                record.getValue(),
                player,
                blow
            );
        }

        if (!called && !blocked) {
            explain(
                player,
                only,
                away ? "away" : seen.isEmpty() ? "none" : "here"
            );
        }
    }

    private static void explain(ServerPlayer player, @Nullable UUID only, String reason) {
        String key = "item.mms_gameplay.mount_whistle.";
        Optional<MountList.Mount> named = list(player)
            .stream()
            .filter(mount -> mount.id().equals(only))
            .findFirst();

        player.sendOverlayMessage(named.isPresent()
            ? Component.translatable(
                key + "one_" + reason,
                named.get().name()
            )
            : Component.translatable(key + reason));
    }

    private static List<Mob> loadedMounts(ServerPlayer player) {
        List<Mob> mounts = new ArrayList<>();

        for (ServerLevel level : player.level().getServer().getAllLevels()) {
            for (Entity entity : level.getAllEntities()) {
                if (entity instanceof Mob mob && player.getUUID().equals(Mounts.namedMountOwner(mob))) {
                    mounts.add(mob);
                }
            }
        }

        return mounts;
    }

    private static MountList.State state(Mob mount, ServerPlayer player) {
        if (mount.level() != player.level()) {
            return MountList.State.AWAY;
        }

        if (isRidden(mount)) {
            return MountList.State.RIDDEN;
        }

        return isHere(mount, player) ? MountList.State.HERE : MountList.State.READY;
    }

    private static boolean load(UUID mount, MountRecords.Entry record, ServerPlayer player, WhistleBlow blow) {
        ServerLevel level = player.level();
        if (PENDING.stream().anyMatch(pending -> pending.mount.equals(mount))) {
            return false;
        }

        ChunkPos chunk = ChunkPos.containing(record.pos());

        level.getChunkSource().addTicketWithRadius(
            TicketType.PORTAL,
            chunk,
            2
        );

        PENDING.add(new Pending(
            mount,
            player.getUUID(),
            record.name(),
            level,
            chunk,
            blow
        ));

        return true;
    }

    private static void tick(MinecraftServer server) {
        Iterator<Pending> calls = PENDING.iterator();

        while (calls.hasNext()) {
            Pending call = calls.next();
            ServerPlayer player = server.getPlayerList().getPlayer(call.player);
            if (player == null || !player.isAlive()) {
                calls.remove();
                continue;
            }

            call.age++;

            if (call.level.getEntityInAnyDimension(call.mount) instanceof Mob mount) {
                calls.remove();

                if (mount.level() != player.level()) {
                    player.sendOverlayMessage(Component.translatable("item.mms_gameplay.mount_whistle.away"));
                    continue;
                }

                if (player.getUUID().equals(Mounts.namedMountOwner(mount)) && !isRidden(mount)) {
                    bring(
                        mount,
                        player,
                        call.blow
                    );
                }

                continue;
            }

            boolean active = call.level.isPositionEntityTicking(call.chunk.getWorldPosition());
            if (active && call.level.areEntitiesLoaded(call.chunk.pack())) {
                call.missing++;
            }

            boolean gone = call.missing > MISSING_AFTER;
            if (!gone && call.age <= LOAD_TIMEOUT) {
                continue;
            }

            if (gone) {
                MountRecords.get(server).remove(call.mount);
            }

            player.sendOverlayMessage(Component.translatable(
                "item.mms_gameplay.mount_whistle.lost",
                call.name
            ));

            calls.remove();
        }
    }

    private static boolean isHere(Mob mount, ServerPlayer player) {
        return mount.level() == player.level()
            && mount.distanceTo(player) < NEAR_DISTANCE + mount.getBbWidth() / 2.0
            && isAhead(mount, player);
    }

    private static boolean isAhead(Mob mount, ServerPlayer player) {
        Vec3 look = Vec3.directionFromRotation(
            0.0F,
            player.getYRot()
        );
        Vec3 offset = mount.position().subtract(player.position()).horizontal();

        return offset.normalize().dot(look) >= AHEAD_COSINE;
    }

    private static boolean isRidden(Mob mount) {
        for (Entity passenger : mount.getIndirectPassengers()) {
            if (passenger instanceof Player) {
                return true;
            }
        }

        return false;
    }

    private static boolean bring(Mob mount, ServerPlayer player, WhistleBlow blow) {
        ServerLevel level = player.level();
        Vec3 place = findPlace(
            mount,
            player
        );

        if (place == null) {
            player.sendOverlayMessage(Component.translatable(
                "item.mms_gameplay.mount_whistle.no_room",
                mount.getName()
            ));

            return false;
        }

        boolean leashed = mount instanceof Leashable leashable && leashable.isLeashed();
        if (leashed) {
            mount.removeLeash();
        }

        mount.getNavigation().stop();

        Entity arrived = mount.teleport(new TeleportTransition(
            level,
            place,
            Vec3.ZERO,
            mount.getYRot(),
            mount.getXRot(),
            TeleportTransition.DO_NOTHING
        ));

        if (arrived == null) {
            return false;
        }

        arrived.resetFallDistance();

        if (leashed) {
            arrived.spawnAtLocation(
                level,
                Items.LEAD
            );
        }

        level.sendParticles(
            ParticleTypes.POOF,
            arrived.getX(),
            arrived.getY(0.5),
            arrived.getZ(),
            16,
            arrived.getBbWidth() / 2.0,
            arrived.getBbHeight() / 4.0,
            arrived.getBbWidth() / 2.0,
            0.02
        );

        blow.pay(player);

        return true;
    }

    private static @Nullable Vec3 findPlace(Mob mount, ServerPlayer player) {
        Vec3 ahead = findPlace(
            mount,
            player,
            0,
            AHEAD_ANGLE
        );

        return ahead != null ? ahead : findPlace(
            mount,
            player,
            AHEAD_ANGLE + ANGLE_STEP,
            180
        );
    }

    private static @Nullable Vec3 findPlace(Mob mount, ServerPlayer player, int fromAngle, int toAngle) {
        double nearest = 2.0 + mount.getBbWidth() / 2.0;

        for (int away = 0; away <= PLACE_RANGE; away++) {
            for (int angle = fromAngle; angle <= toAngle; angle += ANGLE_STEP) {
                for (int side = -1; side <= 1; side += 2) {
                    Vec3 place = placeAt(
                        mount,
                        player,
                        player.getYRot() + angle * side,
                        nearest + away
                    );

                    if (place != null) {
                        return place;
                    }
                }
            }
        }

        return null;
    }

    private static @Nullable Vec3 placeAt(Mob mount, ServerPlayer player, float yaw, double distance) {
        boolean swims = mount instanceof AbstractNautilus;
        Vec3 spot = player.position().add(Vec3.directionFromRotation(
            0.0F,
            yaw
        ).scale(distance));

        for (int height : PLACE_HEIGHTS) {
            BlockPos pos = BlockPos.containing(spot.add(
                0.0,
                height,
                0.0
            ));

            Vec3 place = swims
                ? Vec3.atBottomCenterOf(pos)
                : DismountHelper.findSafeDismountLocation(
                    mount.getType(),
                    player.level(),
                    pos,
                    true
                );

            if (place != null && fits(mount, player, place, swims)) {
                return place;
            }
        }

        return null;
    }

    private static boolean fits(Mob mount, ServerPlayer player, Vec3 place, boolean swims) {
        ServerLevel level = player.level();
        AABB box = mount.getDimensions(mount.getPose()).makeBoundingBox(place);

        boolean medium = swims
            ? level.getFluidState(BlockPos.containing(place)).is(FluidTags.WATER)
            : !level.containsAnyLiquid(box);

        if (!medium || box.intersects(player.getBoundingBox()) || !level.noCollision(mount, box)) {
            return false;
        }

        if (!level.getEntitiesOfClass(Mob.class, box, other -> other != mount && Mounts.isMount(other)).isEmpty()) {
            return false;
        }

        HitResult sight = level.clip(new ClipContext(
            player.getEyePosition(),
            box.getCenter(),
            ClipContext.Block.COLLIDER,
            ClipContext.Fluid.NONE,
            player
        ));

        return sight.getType() == HitResult.Type.MISS;
    }

    private static final class Pending {

        private final UUID mount;

        private final UUID player;

        private final String name;

        private final ServerLevel level;

        private final ChunkPos chunk;

        private final WhistleBlow blow;

        private int age;

        private int missing;

        private Pending(
            UUID mount,
            UUID player,
            String name,
            ServerLevel level,
            ChunkPos chunk,
            WhistleBlow blow
        ) {
            this.mount = mount;
            this.player = player;
            this.name = name;
            this.level = level;
            this.chunk = chunk;
            this.blow = blow;
        }
    }
}
