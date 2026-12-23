package info.mudbourn.mmsgameplay.client.horse;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import info.mudbourn.mmsgameplay.MmsGameplay;
import info.mudbourn.mmsgameplay.horse.MountStance;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

public record StancePose(
    float pitch,
    float roll,
    float rise,
    float slide,
    float hip,
    float frontLoose,
    float backLoose,
    float[] stretch
) {

    public static final RenderStateDataKey<StancePose> KEY = RenderStateDataKey.create(
        () -> MmsGameplay.MOD_ID + ":stance"
    );

    private static final double SHORTEST_LEG = 0.55D;

    private static final double LONGEST_LEG = 1.45D;

    private static final float PAW_RATE = 0.6F;

    private static final float FRONT_REACH = -1.0F;

    private static final float FRONT_PAW = 0.5F;

    private static final float BACK_REACH = 0.5F;

    private static final float BACK_PAW = 0.25F;

    public static StancePose of(MountStance stance, float scale, float partialTick) {
        MountStance.Build build = stance.build();
        if (build == null) {
            return null;
        }

        double pitch = stance.pitch(build, partialTick);
        double roll = stance.roll(build, partialTick);
        double rise = stance.rise(build, partialTick);

        float[] stretch = new float[MountStance.LEGS];
        for (int leg = 0; leg < stretch.length; leg++) {
            double hip = build.hip()
                + rise
                + build.forward(leg) * Math.sin(pitch)
                + build.side(leg) * Math.sin(roll);

            stretch[leg] = (float) Mth.clamp(
                (hip - stance.height(leg, partialTick)) / build.hip(),
                SHORTEST_LEG,
                LONGEST_LEG
            );
        }

        return new StancePose(
            (float) pitch,
            (float) roll,
            (float) rise / scale,
            (float) stance.slide(partialTick) / scale,
            (float) build.hip() / scale,
            (float) stance.frontLoose(partialTick),
            (float) stance.backLoose(partialTick),
            stretch
        );
    }

    public void tilt(PoseStack poseStack) {
        poseStack.translate(
            -slide,
            hip + rise,
            0.0F
        );

        poseStack.rotateDegrees(Axis.XP, pitch * Mth.RAD_TO_DEG);
        poseStack.rotateDegrees(Axis.ZP, -roll * Mth.RAD_TO_DEG);

        poseStack.translate(
            0.0F,
            -hip,
            0.0F
        );
    }

    public void plant(
        ModelPart backLeft,
        ModelPart backRight,
        ModelPart frontLeft,
        ModelPart frontRight,
        float age
    ) {
        float paw = Mth.cos(age * PAW_RATE);

        plant(backLeft, stretch[0], backLoose, BACK_REACH + BACK_PAW * paw);
        plant(backRight, stretch[1], backLoose, BACK_REACH - BACK_PAW * paw);
        plant(frontLeft, stretch[2], frontLoose, FRONT_REACH + FRONT_PAW * paw);
        plant(frontRight, stretch[3], frontLoose, FRONT_REACH - FRONT_PAW * paw);
    }

    public void levelHead(ModelPart head, float strength) {
        head.xRot += pitch * strength;
        head.zRot += roll * strength;
    }

    private void plant(ModelPart leg, float length, float loose, float kick) {
        leg.yScale = Mth.lerp(
            loose,
            length,
            1.0F
        );
        leg.xRot = Mth.lerp(
            loose,
            leg.xRot + pitch,
            kick
        );
        leg.zRot += roll;
    }
}
