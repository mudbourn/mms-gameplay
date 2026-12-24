package info.mudbourn.mmsgameplay.horse;

import java.util.Map;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.phys.Vec3;

public final class MountStance {

    public record Build(double front, double back, double side, double hip) {

        // Legs //
            public double forward(int leg) {
                return leg < 2 ? -back : front;
            }

            public double side(int leg) {
                return leg % 2 == 0 ? side : -side;
            }
        // END Legs //
    }

    public static final int LEGS = 4;

    private static final Build HORSE = new Build(0.69D, 0.48D, 0.2D, 0.69D);

    private static final Build LLAMA = new Build(0.31D, 0.375D, 0.22D, 0.875D);

    private static final Build CAMEL = new Build(0.65D, 0.59D, 0.31D, 1.44D);

    private static final Map<EntityType<?>, Build> BUILDS = Map.of(
        EntityTypes.HORSE, HORSE,
        EntityTypes.SKELETON_HORSE, HORSE,
        EntityTypes.ZOMBIE_HORSE, HORSE,
        EntityTypes.DONKEY, new Build(0.54D, 0.38D, 0.18D, 0.55D),
        EntityTypes.MULE, new Build(0.575D, 0.4D, 0.19D, 0.58D),
        EntityTypes.LLAMA, LLAMA,
        EntityTypes.TRADER_LLAMA, LLAMA,
        EntityTypes.CAMEL, CAMEL,
        EntityTypes.CAMEL_HUSK, CAMEL
    );

    private static final double SMOOTHING = 0.3D;

    private static final double LIFTING = 0.6D;

    private static final double ROLL_STRENGTH = 0.5D;

    private static final double MAX_PITCH = Math.toRadians(45.0D);

    private static final double MAX_ROLL = Math.toRadians(12.0D);

    private static final double MAX_STEP = 2.5D;

    private final AbstractHorse mount;

    private final Eased[] heights = new Eased[LEGS];

    private final Eased slide = new Eased();

    private final Eased frontLoose = new Eased();

    private final Eased backLoose = new Eased();

    private Vec3 lastPosition = Vec3.ZERO;

    public MountStance(AbstractHorse mount) {
        this.mount = mount;

        for (int leg = 0; leg < LEGS; leg++) {
            heights[leg] = new Eased();
        }
    }

    public void tick() {
        Build build = build();
        if (build == null) {
            return;
        }

        keepFeetStill(build);

        if (!isPlanted()) {
            aim(new Footing(
                new double[LEGS],
                0.0D,
                false,
                false
            ));
            return;
        }

        Footing footing = Footing.find(
            mount,
            build,
            pitch(build, 1.0F)
        );

        if (footing != null) {
            aim(footing);
        } else {
            ease();
        }
    }

    public Build build() {
        return mount.isBaby() ? null : BUILDS.get(mount.getType());
    }

    public double height(int leg, float partialTick) {
        return heights[leg].at(partialTick);
    }

    public double slide(float partialTick) {
        return slide.at(partialTick);
    }

    public double frontLoose(float partialTick) {
        return frontLoose.at(partialTick);
    }

    public double backLoose(float partialTick) {
        return backLoose.at(partialTick);
    }

    public double rise(Build build, float partialTick) {
        double lean = (build.front() - build.back()) * Math.sin(pitch(build, partialTick));

        return (front(partialTick) + back(partialTick) - lean) / 2.0D;
    }

    public double pitch(Build build, float partialTick) {
        double lift = (front(partialTick) - back(partialTick)) / (build.front() + build.back());

        return Mth.clamp(
            Math.asin(Mth.clamp(lift, -1.0D, 1.0D)),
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
        Vec3 aside = new Vec3(
            Math.cos(yaw),
            0.0D,
            Math.sin(yaw)
        );

        Vec3 offset = seat.subtract(mount.position());
        double forward = offset.dot(ahead);
        double up = offset.y - build.hip();

        double tiltedForward = forward * Math.cos(pitch) - up * Math.sin(pitch);
        double tiltedUp = forward * Math.sin(pitch) + up * Math.cos(pitch);

        return seat
            .add(ahead.scale(tiltedForward - forward))
            .add(aside.scale(slide(1.0F)))
            .add(
                0.0D,
                tiltedUp - up + rise(build, 1.0F),
                0.0D
            );
    }

    private double front(float partialTick) {
        return (height(2, partialTick) + height(3, partialTick)) / 2.0D;
    }

    private double back(float partialTick) {
        return (height(0, partialTick) + height(1, partialTick)) / 2.0D;
    }

    private void keepFeetStill(Build build) {
        Vec3 moved = mount.position().subtract(lastPosition);
        lastPosition = mount.position();

        double climbed = moved.y;
        double carried = carry(build, moved);

        boolean stepped = mount.onGround() && Math.abs(climbed) <= MAX_STEP;
        boolean dropping = !mount.onGround() && climbed < 0.0D;

        for (Eased height : heights) {
            height.begin();

            if (stepped) {
                height.shift(carried - climbed);
            } else if (dropping && height.value() < 0.0D) {
                height.shift(Math.min(-climbed, -height.value()));
            }
        }
    }

    private double carry(Build build, Vec3 moved) {
        if (frontLoose.target > 0.0D || backLoose.target > 0.0D) {
            return 0.0D;
        }

        double yaw = Math.toRadians(mount.yBodyRot);
        double forward = Math.cos(yaw) * moved.z - Math.sin(yaw) * moved.x;

        return forward * Math.tan(pitch(build, 1.0F));
    }

    private void aim(Footing footing) {
        for (int leg = 0; leg < LEGS; leg++) {
            heights[leg].aim(footing.legs()[leg]);
        }

        slide.aim(footing.slide());
        frontLoose.aim(footing.frontLoose() ? 1.0D : 0.0D);
        backLoose.aim(footing.backLoose() ? 1.0D : 0.0D);

        ease();
    }

    private void ease() {
        for (Eased height : heights) {
            height.ease(height.value < height.target ? LIFTING : SMOOTHING);
        }

        slide.begin();
        slide.ease(SMOOTHING);

        frontLoose.begin();
        frontLoose.ease(SMOOTHING);

        backLoose.begin();
        backLoose.ease(SMOOTHING);
    }

    private boolean isPlanted() {
        return mount.onGround()
            && !mount.isInWater()
            && !mount.isStanding()
            && !(mount instanceof Camel camel && camel.refuseToMove());
    }

    private static final class Eased {

        private double last;

        private double value;

        private double target;

        private void begin() {
            last = value;
        }

        private void shift(double amount) {
            value += amount;
        }

        private void aim(double goal) {
            target = goal;
        }

        private void ease(double rate) {
            value = Mth.lerp(
                rate,
                value,
                target
            );
        }

        private double value() {
            return value;
        }

        private double at(float partialTick) {
            return Mth.lerp(
                partialTick,
                last,
                value
            );
        }
    }
}
