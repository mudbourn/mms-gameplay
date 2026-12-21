package info.mudbourn.mmsgameplay.mixin.bestiary;

import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.RecipeBookMenu;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RecipeBookComponent.class)
public abstract class RecipeBookComponentMixin {

    @Shadow
    @Final
    protected RecipeBookMenu menu;

    @Inject(
        method = "isVisibleAccordingToBookData",
        at = @At("HEAD"),
        cancellable = true
    )
    private void mmsGameplay$keepInventoryBookClosed(CallbackInfoReturnable<Boolean> info) {
        if (menu instanceof InventoryMenu) info.setReturnValue(false);
    }
}
