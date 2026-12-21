package info.mudbourn.mmsgameplay.mixin.bestiary;

import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractRecipeBookScreen.class)
public abstract class AbstractRecipeBookScreenMixin {

    @Inject(
        method = "initButton",
        at = @At("HEAD"),
        cancellable = true
    )
    private void mmsGameplay$hideInventoryRecipeBook(CallbackInfo info) {
        if ((Object) this instanceof InventoryScreen) info.cancel();
    }
}
