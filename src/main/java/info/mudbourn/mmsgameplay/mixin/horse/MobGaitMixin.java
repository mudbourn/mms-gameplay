package info.mudbourn.mmsgameplay.mixin.horse;

import info.mudbourn.mmsgameplay.horse.MountGait;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mob.class)
public abstract class MobGaitMixin {

    @Inject(
        method = "tick",
        at = @At("TAIL")
    )
    private void mmsGameplay$updateGait(CallbackInfo ci) {
        Mob mob = (Mob) (Object) this;
        if (!mob.level().isClientSide()) {
            MountGait.update(mob);
        }
    }
}
