package info.mudbourn.mmsgameplay.mixin.horse;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.animal.equine.Llama;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractHorse.class)
public abstract class LlamaReinsMixin {

    @ModifyExpressionValue(
        method = {
            "canJump",
            "getControllingPassenger",
            "onPlayerJump"
        },
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/animal/equine/AbstractHorse;isSaddled()Z"
        )
    )
    private boolean mmsGameplay$steerWithoutSaddle(boolean saddled) {
        return saddled || (Object) this instanceof Llama llama && llama.isTamed();
    }
}
