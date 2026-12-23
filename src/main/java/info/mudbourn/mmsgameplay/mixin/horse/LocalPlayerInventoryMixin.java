package info.mudbourn.mmsgameplay.mixin.horse;

import info.mudbourn.mmsgameplay.horse.SecondSeat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerInventoryMixin {

    @Shadow
    @Final
    protected Minecraft minecraft;

    @Inject(
        method = "sendOpenInventory",
        at = @At("HEAD"),
        cancellable = true
    )
    private void mmsGameplay$openOwnInventory(CallbackInfo ci) {
        LocalPlayer player = (LocalPlayer) (Object) this;
        if (SecondSeat.isInBack(player)) {
            this.minecraft.gui.setScreen(new InventoryScreen(player));
            ci.cancel();
        }
    }
}
