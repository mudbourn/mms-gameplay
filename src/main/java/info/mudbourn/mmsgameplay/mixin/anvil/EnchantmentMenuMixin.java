package info.mudbourn.mmsgameplay.mixin.anvil;

import info.mudbourn.mmsgameplay.anvil.AnvilCosts;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.EnchantmentMenu;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnchantmentMenu.class)
public abstract class EnchantmentMenuMixin {

    @Shadow
    @Final
    public int[] costs;

    @Inject(
        method = "clickMenuButton",
        at = @At("HEAD")
    )
    private void mmsGameplay$setRequirement(
        Player player,
        int id,
        CallbackInfoReturnable<Boolean> cir
    ) {
        if (id >= 0 && id < this.costs.length) {
            AnvilCosts.setRequirement(this.costs[id]);
        }
    }

    @Inject(
        method = "clickMenuButton",
        at = @At("RETURN")
    )
    private void mmsGameplay$clearRequirement(
        Player player,
        int id,
        CallbackInfoReturnable<Boolean> cir
    ) {
        AnvilCosts.clearRequirement();
    }
}
