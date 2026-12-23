package info.mudbourn.mmsgameplay.whistle;

import info.mudbourn.mmsgameplay.MmsGameplay;
import java.util.Optional;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.PlayerRideable;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import org.jspecify.annotations.Nullable;

public final class Mounts {

    private static final TagKey<EntityType<?>> MOUNTS = TagKey.create(
        Registries.ENTITY_TYPE,
        MmsGameplay.id("whistle_mounts")
    );

    private Mounts() {}

    public static void register() {
        ServerEntityEvents.ENTITY_UNLOAD.register(Mounts::onUnload);

        ServerLifecycleEvents.BEFORE_SAVE.register((server, flush, force) -> recordLoaded(server));
    }

    public static boolean isMount(Mob mob) {
        return mob instanceof AbstractHorse || mob instanceof PlayerRideable || mob.is(MOUNTS);
    }

    public static @Nullable UUID namedMountOwner(Entity entity) {
        if (!(entity instanceof Mob mob) || !(mob instanceof OwnableEntity ownable) || !mob.hasCustomName()) {
            return null;
        }

        if (!isMount(mob) || ownable.getOwnerReference() == null) {
            return null;
        }

        return ownable.getOwnerReference().getUUID();
    }

    private static void onUnload(Entity entity, ServerLevel level) {
        if (!(entity instanceof OwnableEntity)) {
            return;
        }

        Entity.RemovalReason reason = entity.getRemovalReason();
        if (reason == Entity.RemovalReason.CHANGED_DIMENSION) {
            return;
        }

        if (reason != null && reason.shouldDestroy()) {
            MountRecords.get(level.getServer()).remove(entity.getUUID());
            return;
        }

        record(
            entity,
            level
        );
    }

    private static void recordLoaded(MinecraftServer server) {
        for (ServerLevel level : server.getAllLevels()) {
            for (Entity entity : level.getAllEntities()) {
                if (entity instanceof OwnableEntity) {
                    record(
                        entity,
                        level
                    );
                }
            }
        }
    }

    private static void record(Entity entity, ServerLevel level) {
        MountRecords records = MountRecords.get(level.getServer());
        UUID owner = namedMountOwner(entity);
        if (owner == null) {
            records.remove(entity.getUUID());
            return;
        }

        records.put(
            entity.getUUID(),
            new MountRecords.Entry(
                owner,
                entity.getName().getString(),
                Optional.of(EntityType.getKey(entity.getType())),
                level.dimension(),
                entity.blockPosition()
            )
        );
    }
}
