package info.mudbourn.mmsgameplay.mixin.horse;

import info.mudbourn.mmsgameplay.client.horse.StancePose;
import net.minecraft.client.model.animal.llama.LlamaModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.LlamaRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LlamaModel.class)
public abstract class LlamaModelMixin {

    @Unique
    private static final float HEAD_LEVEL = 0.6F;

    @Shadow
    @Final
    private ModelPart head;

    @Shadow
    @Final
    private ModelPart leftHindLeg;

    @Shadow
    @Final
    private ModelPart rightHindLeg;

    @Shadow
    @Final
    private ModelPart leftFrontLeg;

    @Shadow
    @Final
    private ModelPart rightFrontLeg;

    @Inject(
        method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/LlamaRenderState;)V",
        at = @At("TAIL")
    )
    private void mmsGameplay$standOnSlope(LlamaRenderState state, CallbackInfo ci) {
        StancePose pose = state.getData(StancePose.KEY);
        if (pose == null) {
            return;
        }

        pose.levelHead(
            this.head,
            HEAD_LEVEL
        );

        pose.plant(
            this.leftHindLeg,
            this.rightHindLeg,
            this.leftFrontLeg,
            this.rightFrontLeg,
            state.ageInTicks
        );
    }
}
