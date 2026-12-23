package info.mudbourn.mmsgameplay.horse;

import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.animal.equine.SkeletonHorse;
import net.minecraft.world.entity.animal.equine.ZombieHorse;
import net.minecraft.world.phys.Vec3;

public final class UndeadHorses {

    public static final double SKELETON_SPEED = 0.617D;

    public static final double SKELETON_HEALTH = 17.0D;

    public static final double ZOMBIE_HEALTH = 45.0D;

    private static final double VANILLA_SKELETON_HEALTH = 15.0D;

    private static final double VANILLA_ZOMBIE_HEALTH = 25.0D;

    private static final double FLOAT_DEPTH = 1.0D;

    private static final double SHORE_DEPTH = 0.5D;

    private static final double SWIMMING_DEPTH = 0.6D;

    private static final double SUBMERGED_DEPTH = 1.3D;

    private static final double BOB_HEIGHT = 0.1D;

    private static final double BOB_RATE = 0.1D;

    private static final double BUOYANCY = 0.25D;

    private static final double WATER_DRAG = 0.4D;

    private UndeadHorses() {}

    public static void upgrade(AbstractHorse horse) {
        if (horse instanceof SkeletonHorse) {
            upgradeSpeed(horse);

            upgradeHealth(horse, VANILLA_SKELETON_HEALTH, SKELETON_HEALTH);
        } else if (horse instanceof ZombieHorse) {
            upgradeHealth(horse, VANILLA_ZOMBIE_HEALTH, ZOMBIE_HEALTH);
        }
    }

    public static boolean isAfloat(AbstractHorse horse) {
        return horse.level().getFluidState(horse.blockPosition()).is(FluidTags.WATER);
    }

    public static void buoy(AbstractHorse horse) {
        if (!horse.isLocalInstanceAuthoritative() || !isAfloat(horse)) {
            return;
        }

        double depth = horse.getFluidHeight(FluidTags.WATER);
        double bob = BOB_HEIGHT * Math.sin(horse.tickCount * BOB_RATE);
        double restingDepth = horse.horizontalCollision ? SHORE_DEPTH : FLOAT_DEPTH + bob;

        Vec3 movement = horse.getDeltaMovement();

        horse.setDeltaMovement(
            movement.x,
            Mth.lerp(
                WATER_DRAG,
                movement.y + horse.getGravity(),
                (depth - restingDepth) * BUOYANCY
            ),
            movement.z
        );

        if (depth > SWIMMING_DEPTH && depth < SUBMERGED_DEPTH) {
            horse.setOnGround(true);
        }
    }

    private static void upgradeSpeed(AbstractHorse horse) {
        AttributeInstance speed = horse.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null && speed.getBaseValue() != SKELETON_SPEED) {
            speed.setBaseValue(SKELETON_SPEED);
        }
    }

    private static void upgradeHealth(AbstractHorse horse, double from, double to) {
        AttributeInstance health = horse.getAttribute(Attributes.MAX_HEALTH);
        if (health == null || health.getBaseValue() != from) {
            return;
        }

        health.setBaseValue(to);

        horse.setHealth((float) (horse.getHealth() * to / from));
    }
}
