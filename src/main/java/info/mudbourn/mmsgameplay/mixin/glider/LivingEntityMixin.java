package info.mudbourn.mmsgameplay.mixin.glider;

import info.mudbourn.mmsgameplay.glider.GliderEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    @Inject(
        method = "stopRiding",
        at = @At("HEAD"),
        cancellable = true
    )
    private void mmsGameplay$holdBoundGlider(CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;

        if (self.getVehicle() instanceof GliderEntity glider && glider.hasCurseOfBinding() && !glider.hasLanded() && !self.isDeadOrDying()) {
            ci.cancel();
        }
    }

    @Inject(
        method = "dismountVehicle",
        at = @At("HEAD")
    )
    private void mmsGameplay$returnGlider(Entity vehicle, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;

        if (!(self.level() instanceof ServerLevel) || !(vehicle instanceof GliderEntity glider)) {
            return;
        }

        if (glider.hasCurseOfBinding()) {
            glider.giveOrDrop(self);
        }

        self.setDeltaMovement(glider.getDeltaMovement());

        self.syncVelocity = true;
    }
}
