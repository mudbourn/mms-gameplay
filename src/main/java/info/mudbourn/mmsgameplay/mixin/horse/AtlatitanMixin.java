package info.mudbourn.mmsgameplay.mixin.horse;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import info.mudbourn.mmsgameplay.horse.Slope;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "com.github.alexmodguy.alexscaves.server.entity.living.AtlatitanEntity")
public abstract class AtlatitanMixin {

    @WrapOperation(
        method = "tickRidden",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Player;getYRot()F"
        )
    )
    private float mmsGameplay$faceSlope(Player rider, Operation<Float> original) {
        return Slope.guide(
            (LivingEntity) (Object) this,
            original.call(rider)
        );
    }
}
