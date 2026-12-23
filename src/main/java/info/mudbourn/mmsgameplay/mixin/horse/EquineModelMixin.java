package info.mudbourn.mmsgameplay.mixin.horse;

import info.mudbourn.mmsgameplay.client.horse.StancePose;
import net.minecraft.client.model.animal.equine.AbstractEquineModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.EquineRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractEquineModel.class)
public abstract class EquineModelMixin {

    @Unique
    private static final float HEAD_LEVEL = 0.5F;

    @Shadow
    @Final
    protected ModelPart headParts;

    @Shadow
    @Final
    protected ModelPart leftHindLeg;

    @Shadow
    @Final
    protected ModelPart rightHindLeg;

    @Shadow
    @Final
    protected ModelPart leftFrontLeg;

    @Shadow
    @Final
    protected ModelPart rightFrontLeg;

    @Inject(
        method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/EquineRenderState;)V",
        at = @At("TAIL")
    )
    private void mmsGameplay$standOnSlope(EquineRenderState state, CallbackInfo ci) {
        StancePose pose = state.getData(StancePose.KEY);
        if (pose == null) {
            return;
        }

        pose.levelHead(
            this.headParts,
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
