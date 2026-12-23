package info.mudbourn.mmsgameplay.mixin.ghast;

import info.mudbourn.mmsgameplay.ghast.GhastBoost;
import info.mudbourn.mmsgameplay.horse.Momentum;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HappyGhast.class)
public abstract class HappyGhastMixin {

    @Unique
    private static final int RAMP_TICKS = 40;

    @Unique
    private static final double TAPER = 1.0D;

    @Unique
    private final Momentum mmsGameplay$momentum = new Momentum(
        RAMP_TICKS,
        TAPER
    );

    @Inject(
        method = "tick",
        at = @At("TAIL")
    )
    private void mmsGameplay$updateRiddenSpeed(CallbackInfo ci) {
        HappyGhast ghast = (HappyGhast) (Object) this;
        if (!ghast.level().isClientSide()) {
            GhastBoost.update(
                ghast,
                this.mmsGameplay$momentum
            );
        }
    }
}
