package info.mudbourn.mmsgameplay.mixin.horse;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import info.mudbourn.mmsgameplay.horse.MountGait;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Pseudo
@Mixin(targets = "com.github.alexmodguy.alexscaves.server.entity.living.SauropodBaseEntity")
public abstract class SauropodMixin {

    @Unique
    private static final float MAX_BEND = 75.0F;

    @ModifyArg(
        method = "tickWalking",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/util/Mth;approach(FFF)F",
            ordinal = 1
        ),
        index = 1
    )
    private float mmsGameplay$walkBriskly(float pace) {
        return (float) (pace * MountGait.sprintBoost((LivingEntity) (Object) this));
    }

    @ModifyExpressionValue(
        method = "getTargetNeckYRot",
        at = @At(
            value = "INVOKE",
            target = "Lcom/github/alexmodguy/alexscaves/server/entity/living/SauropodBaseEntity;getYHeadRot()F"
        )
    )
    private float mmsGameplay$followRider(float heading) {
        LivingEntity self = (LivingEntity) (Object) this;

        return self.getControllingPassenger() instanceof Player ? self.getYRot() : heading;
    }

    @ModifyReturnValue(
        method = {
            "getTargetNeckYRot",
            "getTargetTailYRot"
        },
        at = @At("TAIL")
    )
    private float mmsGameplay$limitBend(float bend) {
        return Mth.clamp(Mth.wrapDegrees(bend), -MAX_BEND, MAX_BEND);
    }
}
