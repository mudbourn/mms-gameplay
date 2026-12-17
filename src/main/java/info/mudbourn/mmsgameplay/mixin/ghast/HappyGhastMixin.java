package info.mudbourn.mmsgameplay.mixin.ghast;

import info.mudbourn.mmsgameplay.ghast.GhastBoost;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HappyGhast.class)
public abstract class HappyGhastMixin {

    @Inject(
        method = "tick",
        at = @At("TAIL")
    )
    private void mmsGameplay$updateRiddenSpeed(CallbackInfo ci) {
        HappyGhast ghast = (HappyGhast) (Object) this;
        if (!ghast.level().isClientSide()) {
            GhastBoost.update(ghast);
        }
    }
}
