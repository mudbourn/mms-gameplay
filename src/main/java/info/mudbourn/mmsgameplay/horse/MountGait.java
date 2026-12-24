package info.mudbourn.mmsgameplay.horse;

import info.mudbourn.mmsgameplay.MmsGameplay;
import info.mudbourn.mmsgameplay.whistle.Mounts;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.equine.SkeletonHorse;
import net.minecraft.world.entity.monster.Strider;

public final class MountGait {

    private record Pace(double coast, double slowest, double fastest) {}

    private static final TagKey<EntityType<?>> SPRINTING = TagKey.create(
        Registries.ENTITY_TYPE,
        MmsGameplay.id("sprinting_mounts")
    );

    private static final Identifier PACE = MmsGameplay.id("mount_pace");

    private static final Identifier SPRINT = MmsGameplay.id("mount_sprint");

    private static final Identifier STEP = MmsGameplay.id("mount_step");

    private static final Identifier SLOPE = MmsGameplay.id("mount_slope");

    private static final double COAST_SPEED = 0.115D;

    private static final double LOOSE_SKELETON_SPEED = 0.2D;

    private static final double COLD_STRIDER_SPEED = 0.41D;

    private static final double SPRINT_BOOST = 0.5D;

    private static final double COASTING_SLOPE_CUT = 0.4D;

    private static final double FULL_BLOCK = 1.0D;

    private static final double SLOWEST_HORSE = 0.1125D;

    private static final double FASTEST_HORSE = 0.3375D;

    private static final Map<EntityType<?>, Pace> PACES = new HashMap<>();

    static {
        gallop(EntityTypes.CAMEL, 0.407D);
        gallop(EntityTypes.CAMEL_HUSK, 0.407D);
        gallop(EntityTypes.LLAMA, 0.465D);
        gallop(EntityTypes.TRADER_LLAMA, 0.465D);
        gallop(EntityTypes.DONKEY, 0.49D);
        gallop(EntityTypes.MULE, 0.512D);
        gallop(EntityTypes.STRIDER, 0.542D);
        gallop(EntityTypes.ZOMBIE_HORSE, 0.558D);

        gallop(
            EntityTypes.SKELETON_HORSE,
            UndeadHorses.SKELETON_SPEED
        );

        PACES.put(
            EntityTypes.HORSE,
            new Pace(
                COAST_SPEED,
                0.42D,
                0.477D
            )
        );
    }

    private MountGait() {}

    public static void setPace(EntityType<?> type, double coast, double gallop) {
        PACES.put(
            type,
            new Pace(
                coast,
                gallop,
                gallop
            )
        );
    }

    public static void update(Mob mob, Momentum momentum, Slope slope) {
        if (mob.getControllingPassenger() instanceof ServerPlayer rider) {
            if (Mounts.isMount(mob)) {
                ride(
                    mob,
                    rider,
                    momentum,
                    slope
                );
            }

            return;
        }

        momentum.reset();

        if (!Mounts.isMount(mob)) {
            return;
        }

        clear(mob, Attributes.STEP_HEIGHT, STEP);
        clear(mob, Attributes.MOVEMENT_SPEED, SLOPE);

        if (!(mob instanceof SkeletonHorse horse)) {
            clear(mob, Attributes.MOVEMENT_SPEED, PACE);
            clear(mob, Attributes.MOVEMENT_SPEED, SPRINT);
        } else if (!isLeaping(horse)) {
            setSpeed(
                horse,
                LOOSE_SKELETON_SPEED
            );
        }
    }

    public static boolean isGalloping(Mob mob) {
        return mob.getControllingPassenger() instanceof ServerPlayer rider
            && rider.getLastClientInput().sprint();
    }

    public static double sprintBoost(LivingEntity mount) {
        AttributeInstance speed = mount.getAttribute(Attributes.MOVEMENT_SPEED);
        AttributeModifier sprint = speed == null ? null : speed.getModifier(SPRINT);

        return sprint == null ? 1.0D : 1.0D + sprint.amount();
    }

    private static void ride(Mob mob, ServerPlayer rider, Momentum momentum, Slope slope) {
        AttributeInstance step = mob.getAttribute(Attributes.STEP_HEIGHT);
        if (step != null) {
            set(
                step,
                STEP,
                Math.max(0.0D, FULL_BLOCK - step.getBaseValue()),
                AttributeModifier.Operation.ADD_VALUE
            );
        }

        if (mob instanceof SkeletonHorse horse && isLeaping(horse)) {
            return;
        }

        boolean afloat = mob instanceof SkeletonHorse horse && UndeadHorses.isAfloat(horse);
        momentum.update(Momentum.isUrged(rider) && !afloat);

        AttributeInstance speed = mob.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null) {
            return;
        }

        set(
            speed,
            SLOPE,
            -slope.speedCut() * momentum.between(COASTING_SLOPE_CUT, 1.0D),
            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
        );

        Pace pace = PACES.get(mob.getType());
        if (pace != null) {
            double target = momentum.between(
                pace.coast(),
                gallopSpeed(mob, pace)
            );

            setSpeed(
                mob,
                afloat ? pace.coast() : target
            );

            return;
        }

        if (mob.is(SPRINTING)) {
            set(
                speed,
                SPRINT,
                momentum.between(0.0D, SPRINT_BOOST),
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
            );
        }
    }

    private static double gallopSpeed(Mob mob, Pace pace) {
        if (mob instanceof Strider strider && strider.isSuffocating()) {
            return COLD_STRIDER_SPEED;
        }

        return Mth.clampedMap(
            mob.getAttributeBaseValue(Attributes.MOVEMENT_SPEED),
            SLOWEST_HORSE,
            FASTEST_HORSE,
            pace.slowest(),
            pace.fastest()
        );
    }

    private static boolean isLeaping(SkeletonHorse horse) {
        return !horse.onGround() && !UndeadHorses.isAfloat(horse);
    }

    private static void gallop(EntityType<?> type, double speed) {
        setPace(
            type,
            COAST_SPEED,
            speed
        );
    }

    private static void setSpeed(Mob mob, double target) {
        AttributeInstance speed = mob.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) {
            set(
                speed,
                PACE,
                target - speed.getBaseValue(),
                AttributeModifier.Operation.ADD_VALUE
            );
        }
    }

    private static void set(
        AttributeInstance attribute,
        Identifier id,
        double amount,
        AttributeModifier.Operation operation
    ) {
        if (amount == 0.0D) {
            attribute.removeModifier(id);
            return;
        }

        AttributeModifier current = attribute.getModifier(id);
        if (current != null && current.amount() == amount) {
            return;
        }

        attribute.addOrUpdateTransientModifier(new AttributeModifier(
            id,
            amount,
            operation
        ));
    }

    private static void clear(Mob mob, Holder<Attribute> attribute, Identifier id) {
        AttributeInstance instance = mob.getAttribute(attribute);
        if (instance != null) {
            instance.removeModifier(id);
        }
    }
}
