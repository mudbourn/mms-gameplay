package info.mudbourn.mmsgameplay.bestiary;

import info.mudbourn.mmsgameplay.MmsGameplay;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

final class Sightings {

    private static final double RANGE = 24.0;
    private static final double VIEW_DOT = 0.97;
    private static final AttachmentType<Set<Identifier>> SEEN = AttachmentRegistry.create(
        MmsGameplay.id("bestiary_seen"),
        builder -> builder
            .persistent(
                Identifier.CODEC.listOf().xmap(
                    Set::copyOf,
                    List::copyOf
                )
            )
            .copyOnDeath()
    );

    private Sightings() {}

    static void register() {}

    static boolean has(ServerPlayer player, EntityType<?> type) {
        return seen(player).contains(EntityType.getKey(type));
    }

    static boolean look(ServerPlayer player, BestiaryIndex index) {
        Set<Identifier> known = seen(player);
        Set<Identifier> found = new HashSet<>();

        for (Mob mob : player.level().getEntitiesOfClass(
            Mob.class,
            player.getBoundingBox().inflate(RANGE),
            mob -> index.lists(mob.getType()) && !known.contains(EntityType.getKey(mob.getType()))
        )) if (inView(
            player,
            mob
        )) found.add(EntityType.getKey(mob.getType()));

        if (found.isEmpty()) return false;

        found.addAll(known);

        player.setAttached(
            SEEN,
            Set.copyOf(found)
        );

        return true;
    }

    private static boolean inView(ServerPlayer player, Mob mob) {
        Vec3 eye = player.getEyePosition();
        Vec3 offset = mob.getBoundingBox().getCenter().subtract(eye);
        AABB between = player.getBoundingBox().minmax(mob.getBoundingBox());
        ServerLevel level = player.level();

        return offset.lengthSqr() <= RANGE * RANGE
            && offset.normalize().dot(player.getLookAngle()) >= VIEW_DOT
            && !mob.isInvisibleTo(player)
            && level.hasChunksAt(
                (int) Math.floor(between.minX),
                (int) Math.floor(between.minZ),
                (int) Math.floor(between.maxX),
                (int) Math.floor(between.maxZ)
            )
            && player.hasLineOfSight(mob);
    }

    private static Set<Identifier> seen(ServerPlayer player) {
        return player.getAttachedOrElse(
            SEEN,
            Set.of()
        );
    }
}
