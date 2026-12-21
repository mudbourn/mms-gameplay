package info.mudbourn.mmsgameplay.mixin.bestiary;

import info.mudbourn.mmsgameplay.client.bestiary.BestiaryButton;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractRecipeBookScreen.class)
public abstract class AbstractRecipeBookScreenMixin extends Screen {

    protected AbstractRecipeBookScreenMixin(Component title) {
        super(title);
    }

    @Shadow
    protected abstract ScreenPosition getRecipeBookButtonPosition();

    @Inject(
        method = "initButton",
        at = @At("HEAD"),
        cancellable = true
    )
    private void mmsGameplay$openBestiary(CallbackInfo info) {
        if (!((Object) this instanceof InventoryScreen)) return;

        ScreenPosition position = getRecipeBookButtonPosition();

        addRenderableWidget(new BestiaryButton(
            position.x(),
            position.y()
        ));

        info.cancel();
    }
}
