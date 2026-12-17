package info.mudbourn.mmsgameplay.mixin.water;

import info.mudbourn.mmsgameplay.water.WaterCurrents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityCurrentMixin {

    @Unique
    private Vec3 mmsGameplay$beforeFluid = Vec3.ZERO;

    @Inject(
        method = "updateFluidInteraction",
        at = @At("HEAD")
    )
    private void mmsGameplay$rememberMovement(CallbackInfoReturnable<Boolean> cir) {
        Entity self = (Entity) (Object) this;
        if (self instanceof Player || self instanceof AbstractBoat) {
            mmsGameplay$beforeFluid = self.getDeltaMovement();
        }
    }

    @Inject(
        method = "updateFluidInteraction",
        at = @At("RETURN")
    )
    private void mmsGameplay$applyCurrent(CallbackInfoReturnable<Boolean> cir) {
        Entity self = (Entity) (Object) this;
        if (self instanceof Player player) {
            WaterCurrents.swimmer(
                player,
                player.getDeltaMovement().subtract(mmsGameplay$beforeFluid)
            );
        } else if (self instanceof AbstractBoat boat) {
            WaterCurrents.boat(
                boat,
                boat.getDeltaMovement().subtract(mmsGameplay$beforeFluid)
            );
        }
    }
}
