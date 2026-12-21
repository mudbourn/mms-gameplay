package info.mudbourn.mmsgameplay.mixin.bestiary;

import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RecipeBookComponent.class)
public abstract class RecipeBookComponentMixin {

    @Inject(
        method = "isVisibleAccordingToBookData",
        at = @At("HEAD"),
        cancellable = true
    )
    private void mmsGameplay$keepBookClosed(CallbackInfoReturnable<Boolean> info) {
        info.setReturnValue(false);
    }
}
