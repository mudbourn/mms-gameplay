package info.mudbourn.mmsgameplay.horse;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.animal.equine.SkeletonHorse;
import net.minecraft.world.entity.animal.equine.ZombieHorse;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class UndeadHorses {

    public static final double SKELETON_SPEED = 0.854D;

    public static final double SKELETON_HEALTH = 17.0D;

    public static final double ZOMBIE_HEALTH = 45.0D;

    public static final VoxelShape FLOAT_SHAPE = Block.column(
        16.0D,
        0.0D,
        14.0D
    );

    private static final double VANILLA_SKELETON_SPEED = 0.2F;

    private static final double VANILLA_SKELETON_HEALTH = 15.0D;

    private static final double VANILLA_ZOMBIE_HEALTH = 25.0D;

    private static final float FIRE_WEAKNESS = 2.0F;

    private static final float FALL_TOUGHNESS = 0.5F;

    private static final double SINK_DRAG = 0.5D;

    private static final double BUOYANCY = 0.1D;

    private UndeadHorses() {}

    public static void upgrade(AbstractHorse horse) {
        if (horse instanceof SkeletonHorse) {
            replaceBase(
                horse,
                Attributes.MOVEMENT_SPEED,
                VANILLA_SKELETON_SPEED,
                SKELETON_SPEED
            );

            upgradeHealth(horse, VANILLA_SKELETON_HEALTH, SKELETON_HEALTH);
        } else if (horse instanceof ZombieHorse) {
            upgradeHealth(horse, VANILLA_ZOMBIE_HEALTH, ZOMBIE_HEALTH);
        }
    }

    public static float scaleDamage(AbstractHorse horse, DamageSource source, float damage) {
        if (!(horse instanceof ZombieHorse)) {
            return damage;
        }

        if (source.is(DamageTypeTags.IS_FIRE)) {
            return damage * FIRE_WEAKNESS;
        }

        return source.is(DamageTypeTags.IS_FALL) ? damage * FALL_TOUGHNESS : damage;
    }

    public static boolean isAfloat(AbstractHorse horse) {
        return horse.level().getFluidState(horse.blockPosition()).is(FluidTags.WATER);
    }

    public static void buoy(AbstractHorse horse) {
        if (!isAfloat(horse)) {
            return;
        }

        BlockPos pos = horse.blockPosition();
        boolean atSurface = CollisionContext.of(horse).isAbove(FLOAT_SHAPE, pos, true)
            && !horse.level().getFluidState(pos.above()).is(FluidTags.WATER);

        if (atSurface) {
            horse.setOnGround(true);
            return;
        }

        horse.setDeltaMovement(horse.getDeltaMovement().scale(SINK_DRAG).add(
            0.0D,
            BUOYANCY,
            0.0D
        ));
    }

    private static void upgradeHealth(AbstractHorse horse, double from, double to) {
        if (replaceBase(
            horse,
            Attributes.MAX_HEALTH,
            from,
            to
        )) {
            horse.setHealth((float) (horse.getHealth() * to / from));
        }
    }

    private static boolean replaceBase(
        AbstractHorse horse,
        Holder<Attribute> attribute,
        double from,
        double to
    ) {
        AttributeInstance instance = horse.getAttribute(attribute);
        if (instance == null || instance.getBaseValue() != from) {
            return false;
        }

        instance.setBaseValue(to);
        return true;
    }
}
