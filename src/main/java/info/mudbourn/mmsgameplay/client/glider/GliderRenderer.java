package info.mudbourn.mmsgameplay.client.glider;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import info.mudbourn.mmsgameplay.glider.GliderEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;

public class GliderRenderer extends EntityRenderer<GliderEntity, GliderRenderState> {

    private static final float SCALE = 1.5F;

    private final ItemModelResolver itemModelResolver;

    public GliderRenderer(EntityRendererProvider.Context context) {
        super(context);

        this.itemModelResolver = context.getItemModelResolver();
    }

    @Override
    public GliderRenderState createRenderState() {
        return new GliderRenderState();
    }

    @Override
    public void extractRenderState(GliderEntity entity, GliderRenderState state, float partialTicks) {
        super.extractRenderState(
            entity,
            state,
            partialTicks
        );

        state.yRot = Mth.rotLerp(
            partialTicks,
            entity.yRotO,
            entity.getYRot()
        );

        state.xRot = Mth.lerp(
            partialTicks,
            entity.xRotO,
            entity.getXRot()
        );

        state.roll = entity.getRoll();

        this.itemModelResolver.updateForNonLiving(
            state.item,
            entity.getModelStack(),
            ItemDisplayContext.NONE,
            entity
        );
    }

    @Override
    public void submit(GliderRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        if (!state.item.isEmpty()) {
            poseStack.pushPose();

            poseStack.rotate(Axis.YP, (float) Math.toRadians(-state.yRot));

            poseStack.rotate(Axis.XP, (float) Math.toRadians(state.xRot));

            poseStack.translate(
                0.0F,
                1.2F,
                -0.05F
            );

            poseStack.rotate(Axis.ZP, state.roll);

            poseStack.scale(
                SCALE,
                SCALE,
                SCALE
            );

            poseStack.rotate(Axis.YP, (float) Math.PI);

            state.item.submit(
                poseStack,
                collector,
                state.lightCoords,
                OverlayTexture.NO_OVERLAY,
                state.outlineColor
            );

            poseStack.popPose();
        }

        super.submit(
            state,
            poseStack,
            collector,
            camera
        );
    }
}
