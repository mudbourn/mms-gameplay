package info.mudbourn.mmsgameplay.mixin.horse;

import info.mudbourn.mmsgameplay.horse.HorseGait;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractHorse.class)
public abstract class AbstractHorseMixin {

    @Inject(
        method = "tick",
        at = @At("TAIL")
    )
    private void mmsGameplay$updateGait(CallbackInfo ci) {
        AbstractHorse horse = (AbstractHorse) (Object) this;
        if (!horse.level().isClientSide()) {
            HorseGait.update(horse);
        }
    }
}
