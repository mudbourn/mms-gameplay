package info.mudbourn.mmsgameplay.mixin.horse;

import com.mojang.blaze3d.vertex.PoseStack;
import info.mudbourn.mmsgameplay.client.horse.StancePose;
import info.mudbourn.mmsgameplay.horse.StanceCarrier;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {

    @Inject(
        method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V",
        at = @At("TAIL")
    )
    private void mmsGameplay$readStance(
        LivingEntity entity,
        LivingEntityRenderState state,
        float partialTick,
        CallbackInfo ci
    ) {
        if (entity instanceof StanceCarrier mount) {
            state.setData(
                StancePose.KEY,
                StancePose.of(
                    mount.mmsGameplay$getStance(),
                    state.scale,
                    partialTick
                )
            );
        }
    }

    @Inject(
        method = "setupRotations",
        at = @At("TAIL")
    )
    private void mmsGameplay$tiltToSlope(
        LivingEntityRenderState state,
        PoseStack poseStack,
        float bodyRot,
        float scale,
        CallbackInfo ci
    ) {
        StancePose pose = state.getData(StancePose.KEY);
        if (pose != null) {
            pose.tilt(poseStack);
        }
    }
}
