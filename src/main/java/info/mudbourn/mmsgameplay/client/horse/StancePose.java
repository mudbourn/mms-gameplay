package info.mudbourn.mmsgameplay.client.horse;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import info.mudbourn.mmsgameplay.MmsGameplay;
import info.mudbourn.mmsgameplay.horse.MountStance;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

public record StancePose(float pitch, float roll, float rise, float hip, float[] legs) {

    public static final RenderStateDataKey<StancePose> KEY = RenderStateDataKey.create(
        () -> MmsGameplay.MOD_ID + ":stance"
    );

    private static final double MAX_LEG_SHIFT = 0.25D;

    private static final float PIXELS = 16.0F;

    public static StancePose of(MountStance stance, float scale, float partialTick) {
        MountStance.Build build = stance.build();
        if (build == null) {
            return null;
        }

        double pitch = stance.pitch(build, partialTick);
        double roll = stance.roll(build, partialTick);
        double rise = stance.rise(partialTick);

        float[] legs = new float[MountStance.LEGS];
        for (int leg = 0; leg < legs.length; leg++) {
            double hipRise = rise
                + MountStance.forward(leg) * build.forward() * Math.sin(pitch)
                + MountStance.side(leg) * build.side() * Math.sin(roll);

            legs[leg] = (float) Mth.clamp(
                stance.height(leg, partialTick) - hipRise,
                -MAX_LEG_SHIFT,
                MAX_LEG_SHIFT
            ) * PIXELS / scale;
        }

        return new StancePose(
            (float) pitch,
            (float) roll,
            (float) rise / scale,
            (float) build.hip() / scale,
            legs
        );
    }

    public void tilt(PoseStack poseStack) {
        poseStack.translate(
            0.0F,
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

    public void plant(ModelPart backLeft, ModelPart backRight, ModelPart frontLeft, ModelPart frontRight) {
        plant(backLeft, legs[0]);
        plant(backRight, legs[1]);
        plant(frontLeft, legs[2]);
        plant(frontRight, legs[3]);
    }

    public void levelHead(ModelPart head, float strength) {
        head.xRot += pitch * strength;
        head.zRot += roll * strength;
    }

    private void plant(ModelPart leg, float lift) {
        leg.y -= lift;
        leg.xRot += pitch;
        leg.zRot += roll;
    }
}
