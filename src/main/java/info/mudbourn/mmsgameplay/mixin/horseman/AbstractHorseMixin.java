package info.mudbourn.mmsgameplay.mixin.horseman;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = AbstractHorse.class, priority = 1500)
public abstract class AbstractHorseMixin {

    @WrapOperation(
        method = "horseman$isHitched",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/animal/equine/AbstractHorse;isLeashed()Z"
        )
    )
    private boolean mmsGameplay$countUnrestoredLeash(AbstractHorse horse, Operation<Boolean> isLeashed) {
        return isLeashed.call(horse) || horse.getLeashData() != null;
    }
}
