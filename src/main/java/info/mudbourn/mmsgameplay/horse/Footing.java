package info.mudbourn.mmsgameplay.horse;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;

public record Footing(double[] legs, double slide, boolean frontLoose, boolean backLoose) {

    private static final double STEP = 1.0D;

    private static final double SEARCH_DEPTH = 3.0D;

    private static final double NOTHING = -SEARCH_DEPTH - 1.0D;

    private static final double EDGE = 0.01D;

    private static final double SLIDE_STEP = 0.1D;

    private static final int SLIDE_STEPS = 6;

    private static final double REAR_LIFT = 0.66D;

    private static final double RUMP_DROP = 0.46D;

    private static final double DANGLE = 0.2D;

    public static Footing find(LivingEntity mount, MountStance.Build build, double pitch) {
        double[] best = null;
        double bestSlide = 0.0D;
        int mostHeld = 0;

        for (int step = 0; step <= SLIDE_STEPS; step++) {
            for (int side = -1; side <= 1; side += 2) {
                double slide = step * SLIDE_STEP * side;
                double[] grounds = grounds(
                    mount,
                    build,
                    Math.cos(pitch),
                    slide
                );
                int held = held(grounds);

                if (held > mostHeld) {
                    best = grounds;
                    bestSlide = slide;
                    mostHeld = held;
                }
            }

            if (mostHeld == MountStance.LEGS) {
                break;
            }
        }

        return best == null ? null : settle(
            mount,
            best,
            bestSlide
        );
    }

    private static Footing settle(LivingEntity mount, double[] grounds, double slide) {
        double back = pair(grounds, 0);
        double front = pair(grounds, 2);

        boolean cliff = Math.abs(front - back) > STEP + EDGE && !isSlope(
            mount,
            slide,
            front,
            back
        );

        boolean frontLoose = cliff && front < back;
        boolean backLoose = cliff && back < front;

        if (frontLoose) {
            front = back + REAR_LIFT;
        } else if (backLoose) {
            back = front - RUMP_DROP;
        }

        return new Footing(
            new double[] {
                backLoose ? back : reach(grounds[0], back),
                backLoose ? back : reach(grounds[1], back),
                frontLoose ? front : reach(grounds[2], front),
                frontLoose ? front : reach(grounds[3], front)
            },
            slide,
            frontLoose,
            backLoose
        );
    }

    private static double pair(double[] grounds, int first) {
        double higher = Math.max(grounds[first], grounds[first + 1]);
        double lower = Math.min(grounds[first], grounds[first + 1]);

        return higher - lower > STEP + EDGE ? higher : (higher + lower) / 2.0D;
    }

    private static double reach(double ground, double pair) {
        return ground < pair - STEP ? pair - DANGLE : ground;
    }

    private static boolean isSlope(LivingEntity mount, double slide, double front, double back) {
        double middle = ground(
            mount,
            0.0D,
            slide
        );

        return middle > Math.min(front, back) + EDGE
            && middle < Math.max(front, back) - EDGE;
    }

    private static int held(double[] grounds) {
        int held = 0;
        for (double ground : grounds) {
            if (ground >= -STEP - EDGE) {
                held++;
            }
        }

        return held;
    }

    private static double[] grounds(
        LivingEntity mount,
        MountStance.Build build,
        double spread,
        double slide
    ) {
        double[] grounds = new double[MountStance.LEGS];
        for (int leg = 0; leg < grounds.length; leg++) {
            grounds[leg] = ground(
                mount,
                build.forward(leg) * spread,
                build.side(leg) + slide
            );
        }

        return grounds;
    }

    private static double ground(LivingEntity mount, double forward, double side) {
        double yaw = Math.toRadians(mount.yBodyRot);
        double x = mount.getX() - Math.sin(yaw) * forward + Math.cos(yaw) * side;
        double z = mount.getZ() + Math.cos(yaw) * forward + Math.sin(yaw) * side;

        return ground(
            mount,
            x,
            mount.getY(),
            z
        );
    }

    static double ground(LivingEntity mount, double x, double feet, double z) {
        Level level = mount.level();
        CollisionContext context = CollisionContext.of(mount);

        for (int y = Mth.floor(feet + STEP); y >= Mth.floor(feet - SEARCH_DEPTH) - 1; y--) {
            BlockPos pos = BlockPos.containing(x, y, z);
            double top = NOTHING;

            for (AABB box : level.getBlockState(pos).getCollisionShape(level, pos, context).toAabbs()) {
                double height = y + box.maxY - feet;
                boolean under = x - pos.getX() >= box.minX
                    && x - pos.getX() <= box.maxX
                    && z - pos.getZ() >= box.minZ
                    && z - pos.getZ() <= box.maxZ;

                if (under && height <= STEP + EDGE) {
                    top = Math.max(top, height);
                }
            }

            if (top > NOTHING) {
                return top;
            }
        }

        return NOTHING;
    }
}
