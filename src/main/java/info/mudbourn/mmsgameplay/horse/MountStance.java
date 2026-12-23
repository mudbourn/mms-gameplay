package info.mudbourn.mmsgameplay.horse;

import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class MountStance {

    public record Build(double forward, double side, double hip) {}

    public static final int LEGS = 4;

    private static final Map<EntityType<?>, Build> BUILDS = Map.of(
        EntityTypes.HORSE, new Build(0.55D, 0.2D, 0.69D),
        EntityTypes.SKELETON_HORSE, new Build(0.55D, 0.2D, 0.69D),
        EntityTypes.ZOMBIE_HORSE, new Build(0.55D, 0.2D, 0.69D),
        EntityTypes.DONKEY, new Build(0.48D, 0.18D, 0.55D),
        EntityTypes.MULE, new Build(0.5D, 0.19D, 0.58D),
        EntityTypes.LLAMA, new Build(0.35D, 0.22D, 0.875D),
        EntityTypes.TRADER_LLAMA, new Build(0.35D, 0.22D, 0.875D),
        EntityTypes.CAMEL, new Build(0.62D, 0.31D, 1.44D),
        EntityTypes.CAMEL_HUSK, new Build(0.62D, 0.31D, 1.44D)
    );

    private static final double REACH = 1.0D;

    private static final double SEARCH_DEPTH = 1.5D;

    private static final double SMOOTHING = 0.3D;

    private static final double ROLL_STRENGTH = 0.5D;

    private static final double MAX_PITCH = Math.toRadians(30.0D);

    private static final double MAX_ROLL = Math.toRadians(12.0D);

    private static final double EDGE = 1.0E-4D;

    private final AbstractHorse mount;

    private final double[] heights = new double[LEGS];

    private final double[] lastHeights = new double[LEGS];

    public MountStance(AbstractHorse mount) {
        this.mount = mount;
    }

    public void tick() {
        Build build = build();
        if (build == null) {
            return;
        }

        boolean planted = isPlanted();

        double yaw = Math.toRadians(mount.yBodyRot);
        double sin = Math.sin(yaw);
        double cos = Math.cos(yaw);

        for (int leg = 0; leg < LEGS; leg++) {
            double forward = forward(leg) * build.forward();
            double side = side(leg) * build.side();

            double target = planted
                ? groundHeight(
                    mount.getX() - sin * forward + cos * side,
                    mount.getZ() + cos * forward + sin * side
                )
                : 0.0D;

            lastHeights[leg] = heights[leg];
            heights[leg] = Mth.lerp(
                SMOOTHING,
                heights[leg],
                target
            );
        }
    }

    public Build build() {
        return mount.isBaby() ? null : BUILDS.get(mount.getType());
    }

    // Legs //
        public static int forward(int leg) {
            return leg < 2 ? -1 : 1;
        }

        public static int side(int leg) {
            return leg % 2 == 0 ? 1 : -1;
        }
    // END Legs //

    public double height(int leg, float partialTick) {
        return Mth.lerp(
            partialTick,
            lastHeights[leg],
            heights[leg]
        );
    }

    public double rise(float partialTick) {
        double total = 0.0D;
        for (int leg = 0; leg < LEGS; leg++) {
            total += height(leg, partialTick);
        }

        return total / LEGS;
    }

    public double pitch(Build build, float partialTick) {
        double front = height(2, partialTick) + height(3, partialTick);
        double back = height(0, partialTick) + height(1, partialTick);

        return Mth.clamp(
            Math.atan2(front - back, 4.0D * build.forward()),
            -MAX_PITCH,
            MAX_PITCH
        );
    }

    public double roll(Build build, float partialTick) {
        double left = height(0, partialTick) + height(2, partialTick);
        double right = height(1, partialTick) + height(3, partialTick);

        return Mth.clamp(
            Math.atan2(left - right, 4.0D * build.side()) * ROLL_STRENGTH,
            -MAX_ROLL,
            MAX_ROLL
        );
    }

    public Vec3 moveSeat(Vec3 seat) {
        Build build = build();
        if (build == null) {
            return seat;
        }

        double pitch = pitch(build, 1.0F);
        double yaw = Math.toRadians(mount.yBodyRot);
        Vec3 ahead = new Vec3(
            -Math.sin(yaw),
            0.0D,
            Math.cos(yaw)
        );

        Vec3 offset = seat.subtract(mount.position());
        double forward = offset.dot(ahead);
        double up = offset.y - build.hip();

        double tiltedForward = forward * Math.cos(pitch) - up * Math.sin(pitch);
        double tiltedUp = forward * Math.sin(pitch) + up * Math.cos(pitch);

        return seat
            .add(ahead.scale(tiltedForward - forward))
            .add(
                0.0D,
                tiltedUp - up + rise(1.0F),
                0.0D
            );
    }

    private boolean isPlanted() {
        return mount.onGround()
            && !mount.isInWater()
            && !mount.isStanding()
            && !(mount instanceof Camel camel && camel.refuseToMove());
    }

    private double groundHeight(double x, double z) {
        Level level = mount.level();
        double feet = mount.getY();
        double highest = feet - SEARCH_DEPTH - EDGE;
        boolean found = false;

        for (int y = Mth.floor(feet + REACH); y >= Mth.floor(feet - SEARCH_DEPTH) - 1; y--) {
            BlockPos pos = BlockPos.containing(x, y, z);

            for (AABB box : level.getBlockState(pos).getCollisionShape(level, pos).toAabbs()) {
                double top = y + box.maxY;
                if (x - pos.getX() >= box.minX
                    && x - pos.getX() <= box.maxX
                    && z - pos.getZ() >= box.minZ
                    && z - pos.getZ() <= box.maxZ
                    && top >= highest
                    && top <= feet + REACH + EDGE) {
                    highest = top;
                    found = true;
                }
            }
        }

        return found ? Math.max(highest - feet, -REACH) : 0.0D;
    }
}
