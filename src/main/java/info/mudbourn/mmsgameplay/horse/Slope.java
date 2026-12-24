package info.mudbourn.mmsgameplay.horse;

import info.mudbourn.mmsgameplay.MmsGameplay;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public final class Slope {

    private static final TagKey<EntityType<?>> FOUR_LEGGED = TagKey.create(
        Registries.ENTITY_TYPE,
        MmsGameplay.id("four_legged_mounts")
    );

    private static final TagKey<EntityType<?>> UNSLOWED = TagKey.create(
        Registries.ENTITY_TYPE,
        MmsGameplay.id("unslowed_by_slopes")
    );

    private static final double SMOOTHING = 0.2D;

    private static final double GENTLE = 0.3D;

    private static final double STEEP = 0.9D;

    private static final double MOVING = 0.03D;

    private static final double REACH = 2.0D;

    private static final double SAMPLE = 0.5D;

    private static final double STEP = 1.0D;

    private static final double EDGE = 0.1D;

    private static final double CLIMB_CUT = 0.25D;

    private static final double DESCENT_CUT = 0.35D;

    private static final double PULL = 0.8D;

    private static final double FULL_PULL_ANGLE = 35.0D;

    private static final double NO_PULL_ANGLE = 65.0D;

    private final Mob mount;

    private Vec3 lastPosition = Vec3.ZERO;

    private boolean wasGrounded;

    private double east;

    private double south;

    public Slope(Mob mount) {
        this.mount = mount;
    }

    public static float guide(LivingEntity mount, float yaw) {
        return mount instanceof SlopeCarrier carrier
            ? carrier.mmsGameplay$getSlope().guide(yaw)
            : yaw;
    }

    public void tick() {
        if (!(mount.getControllingPassenger() instanceof Player) || !mount.is(FOUR_LEGGED)) {
            east = 0.0D;
            south = 0.0D;
            wasGrounded = false;
            return;
        }

        double travelled = mount.position().subtract(lastPosition).horizontalDistance();

        if (wasGrounded && mount.isLocalInstanceAuthoritative()) {
            keepFooting(travelled);
        }

        lastPosition = mount.position();
        wasGrounded = mount.onGround() && !mount.isInWater();

        if (mount.isInWater() || travelled < MOVING) {
            ease(0.0D, 0.0D);
        } else if (wasGrounded) {
            ease(
                grade(1, 0),
                grade(0, 1)
            );
        }
    }

    public double speedCut() {
        if (mount.is(UNSLOWED)) {
            return 0.0D;
        }

        double yaw = Math.toRadians(mount.getYRot());
        double climb = Math.cos(yaw) * south - Math.sin(yaw) * east;

        return steepness(Math.abs(climb)) * (climb > 0.0D ? CLIMB_CUT : DESCENT_CUT);
    }

    private float guide(float yaw) {
        double steepness = steepness(Math.hypot(east, south));
        if (steepness == 0.0D) {
            return yaw;
        }

        double uphill = Math.toDegrees(Math.atan2(-east, south));
        double turn = Mth.wrapDegrees(uphill - yaw);
        if (Math.abs(turn) > 90.0D) {
            turn = Mth.wrapDegrees(turn + 180.0D);
        }

        double pull = Mth.clampedMap(
            Math.abs(turn),
            FULL_PULL_ANGLE,
            NO_PULL_ANGLE,
            PULL,
            0.0D
        );

        return (float) (yaw + turn * pull * steepness);
    }

    private void keepFooting(double travelled) {
        if (mount.onGround()
            || mount.isInWater()
            || mount.getDeltaMovement().y > 0.0D
            || steepness(Math.hypot(grade(1, 0), grade(0, 1))) == 0.0D) {
            return;
        }

        double drop = STEP + travelled + EDGE;
        if (mount.level().noCollision(mount, mount.getBoundingBox().expandTowards(0.0D, -drop, 0.0D))) {
            return;
        }

        mount.move(
            MoverType.SELF,
            new Vec3(0.0D, -drop, 0.0D)
        );
    }

    private void ease(double targetEast, double targetSouth) {
        east = Mth.lerp(
            SMOOTHING,
            east,
            targetEast
        );
        south = Mth.lerp(
            SMOOTHING,
            south,
            targetSouth
        );
    }

    private double grade(int stepX, int stepZ) {
        double reach = Math.max(REACH, mount.getBbWidth());
        double feet = mount.getY() + Footing.ground(
            mount,
            mount.getX(),
            mount.getY(),
            mount.getZ()
        );
        double ahead = climb(
            feet,
            stepX,
            stepZ,
            reach
        );
        double behind = climb(
            feet,
            -stepX,
            -stepZ,
            reach
        );

        return (ahead - behind) / (2.0D * reach);
    }

    private double climb(double start, int stepX, int stepZ, double reach) {
        double feet = start;

        for (double distance = SAMPLE; distance <= reach; distance += SAMPLE) {
            double x = mount.getX() + stepX * distance;
            double z = mount.getZ() + stepZ * distance;
            double rise = Footing.ground(
                mount,
                x,
                feet,
                z
            );
            double wall = Footing.ground(
                mount,
                x,
                feet + rise,
                z
            );

            if (rise < -STEP - EDGE || wall > EDGE) {
                break;
            }

            feet += rise;
        }

        return feet - start;
    }

    private static double steepness(double grade) {
        return Mth.clampedMap(
            grade,
            GENTLE,
            STEEP,
            0.0D,
            1.0D
        );
    }
}
