package info.mudbourn.mmsgameplay.mixin.horse;

import info.mudbourn.mmsgameplay.horse.MountGait;
import info.mudbourn.mmsgameplay.horse.Momentum;
import info.mudbourn.mmsgameplay.horse.Slope;
import info.mudbourn.mmsgameplay.horse.SlopeCarrier;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mob.class)
public abstract class MobGaitMixin implements SlopeCarrier {

    @Unique
    private static final int RAMP_TICKS = 100;

    @Unique
    private static final double TAPER = 3.0D;

    @Unique
    private final Momentum mmsGameplay$momentum = new Momentum(
        RAMP_TICKS,
        TAPER
    );

    @Unique
    private final Slope mmsGameplay$slope = new Slope((Mob) (Object) this);

    @Override
    public Slope mmsGameplay$getSlope() {
        return this.mmsGameplay$slope;
    }

    @Inject(
        method = "tick",
        at = @At("TAIL")
    )
    private void mmsGameplay$updateGait(CallbackInfo ci) {
        this.mmsGameplay$slope.tick();

        Mob mob = (Mob) (Object) this;
        if (!mob.level().isClientSide()) {
            MountGait.update(
                mob,
                this.mmsGameplay$momentum,
                this.mmsGameplay$slope
            );
        }
    }
}
