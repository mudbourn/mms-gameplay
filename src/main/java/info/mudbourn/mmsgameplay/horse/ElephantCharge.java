package info.mudbourn.mmsgameplay.horse;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.Vec3;

public final class ElephantCharge {

    private static final Identifier ELEPHANT = Identifier.fromNamespaceAndPath("naturalist", "elephant");

    private static final double COAST = 0.383D;

    private static final double GALLOP = 1.317D;

    private static final double CHARGE_SPEED = 0.3D;

    private static final double REACH = 0.75D;

    private static final double SHOVE = 0.9D;

    private static final double LIFT = 0.45D;

    private static final float DAMAGE = 6.0F;

    private ElephantCharge() {}

    public static void register() {
        ServerLifecycleEvents.SERVER_STARTING.register(server -> BuiltInRegistries.ENTITY_TYPE
            .getOptional(ELEPHANT)
            .ifPresent(type -> MountGait.setPace(
                type,
                COAST,
                GALLOP
            )));
    }

    public static void update(Mob elephant, Vec3 movement) {
        if (!(elephant.level() instanceof ServerLevel level)
            || movement.horizontalDistance() < CHARGE_SPEED
            || !MountGait.isGalloping(elephant)) {
            return;
        }

        Vec3 heading = movement.horizontal().normalize();

        for (Mob mob : level.getEntitiesOfClass(
            Mob.class,
            elephant.getBoundingBox().inflate(REACH),
            mob -> canShove(elephant, mob)
        )) {
            shove(
                level,
                elephant,
                mob,
                heading
            );
        }
    }

    private static boolean canShove(Mob elephant, Mob mob) {
        boolean owned = mob instanceof OwnableEntity ownable && ownable.getOwnerReference() != null;

        return mob != elephant
            && mob.isAlive()
            && mob.onGround()
            && !owned
            && !mob.isPassengerOfSameVehicle(elephant);
    }

    private static void shove(ServerLevel level, Mob elephant, Mob mob, Vec3 heading) {
        Vec3 offset = mob.position().subtract(elephant.position());
        double side = heading.x * offset.z - heading.z * offset.x < 0.0D ? -1.0D : 1.0D;

        if (mob instanceof Enemy) {
            mob.hurtServer(
                level,
                level.damageSources().mobAttack(elephant),
                DAMAGE
            );
        }

        double grip = 1.0D - mob.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);

        mob.setDeltaMovement(
            -heading.z * side * SHOVE * grip,
            LIFT * grip,
            heading.x * side * SHOVE * grip
        );

        mob.needsSync = true;
    }
}
