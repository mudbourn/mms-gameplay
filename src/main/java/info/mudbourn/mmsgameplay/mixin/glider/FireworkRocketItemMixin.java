package info.mudbourn.mmsgameplay.mixin.glider;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import info.mudbourn.mmsgameplay.glider.GliderEntity;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.FireworkRocketItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FireworkRocketItem.class)
public abstract class FireworkRocketItemMixin {

    @ModifyExpressionValue(
        method = "use",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;isFallFlying()Z")
    )
    private boolean mmsGameplay$boostOnGlider(boolean original, @com.llamalad7.mixinextras.sugar.Local(argsOnly = true) Player player) {
        return original || player.getVehicle() instanceof GliderEntity;
    }

    @ModifyReturnValue(
        method = "use",
        at = @At("RETURN")
    )
    private InteractionResult mmsGameplay$keepGliderSwing(InteractionResult result, @com.llamalad7.mixinextras.sugar.Local(argsOnly = true) Player player) {
        if (result == InteractionResult.SUCCESS && player.getVehicle() instanceof GliderEntity) {
            return InteractionResult.SUCCESS_SERVER;
        }
        return result;
    }
}
