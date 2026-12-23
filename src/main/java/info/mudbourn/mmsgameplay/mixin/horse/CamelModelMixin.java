package info.mudbourn.mmsgameplay.mixin.horse;

import com.llamalad7.mixinextras.sugar.Local;
import info.mudbourn.mmsgameplay.client.horse.StancePose;
import net.minecraft.client.model.animal.camel.CamelModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.CamelRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CamelModel.class)
public abstract class CamelModelMixin {

    @Unique
    private static final float HEAD_LEVEL = 0.8F;

    @Shadow
    @Final
    protected ModelPart head;

    @Unique
    private ModelPart mmsGameplay$leftHindLeg;

    @Unique
    private ModelPart mmsGameplay$rightHindLeg;

    @Unique
    private ModelPart mmsGameplay$leftFrontLeg;

    @Unique
    private ModelPart mmsGameplay$rightFrontLeg;

    @Inject(
        method = "<init>",
        at = @At("TAIL")
    )
    private void mmsGameplay$findLegs(CallbackInfo ci, @Local(argsOnly = true) ModelPart root) {
        this.mmsGameplay$leftHindLeg = root.getChild("left_hind_leg");
        this.mmsGameplay$rightHindLeg = root.getChild("right_hind_leg");
        this.mmsGameplay$leftFrontLeg = root.getChild("left_front_leg");
        this.mmsGameplay$rightFrontLeg = root.getChild("right_front_leg");
    }

    @Inject(
        method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/CamelRenderState;)V",
        at = @At("TAIL")
    )
    private void mmsGameplay$standOnSlope(CamelRenderState state, CallbackInfo ci) {
        StancePose pose = state.getData(StancePose.KEY);
        if (pose == null) {
            return;
        }

        pose.levelHead(
            this.head,
            HEAD_LEVEL
        );

        pose.plant(
            this.mmsGameplay$leftHindLeg,
            this.mmsGameplay$rightHindLeg,
            this.mmsGameplay$leftFrontLeg,
            this.mmsGameplay$rightFrontLeg,
            state.ageInTicks
        );
    }
}
