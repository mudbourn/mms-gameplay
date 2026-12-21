package info.mudbourn.mmsgameplay.mixin.bestiary;

import info.mudbourn.mmsgameplay.client.bestiary.BestiaryButton;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.CreativeModeTab;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CreativeModeInventoryScreen.class)
public abstract class CreativeModeInventoryScreenMixin extends AbstractContainerScreen<CreativeModeInventoryScreen.ItemPickerMenu> {

    @Unique
    private static final int BUTTON_LEFT = 168;

    @Unique
    private static final int BUTTON_TOP = 20;

    @Unique
    private BestiaryButton mmsGameplay$bestiary;

    private CreativeModeInventoryScreenMixin(CreativeModeInventoryScreen.ItemPickerMenu menu, Inventory inventory, Component title) {
        super(
            menu,
            inventory,
            title
        );
    }

    @Shadow
    public abstract boolean isInventoryOpen();

    @Inject(
        method = "init",
        at = @At("TAIL")
    )
    private void mmsGameplay$addBestiary(CallbackInfo info) {
        if (!minecraft.player.hasInfiniteMaterials()) return;

        mmsGameplay$bestiary = addRenderableWidget(new BestiaryButton(
            leftPos + BUTTON_LEFT,
            topPos + BUTTON_TOP
        ));

        mmsGameplay$bestiary.visible = isInventoryOpen();
    }

    @Inject(
        method = "selectTab",
        at = @At("TAIL")
    )
    private void mmsGameplay$showBestiary(CreativeModeTab tab, CallbackInfo info) {
        if (mmsGameplay$bestiary != null) mmsGameplay$bestiary.visible = isInventoryOpen();
    }
}
