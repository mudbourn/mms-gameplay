package info.mudbourn.mmsgameplay.mixin.bundle;

import info.mudbourn.mmsgameplay.bundle.BundleOpening;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(BundleItem.class)
public abstract class BundleItemMixin {

    @Inject(
        method = "use",
        at = @At("HEAD"),
        cancellable = true
    )
    private void mmsGameplay$openContainer(
        Level level,
        Player player,
        InteractionHand hand,
        CallbackInfoReturnable<InteractionResult> cir
    ) {
        if (player instanceof ServerPlayer serverPlayer) {
            BundleOpening.open(serverPlayer, hand);
        }

        cir.setReturnValue(InteractionResult.SUCCESS);
    }

    @Inject(
        method = "overrideStackedOnOther",
        at = @At("HEAD"),
        cancellable = true
    )
    private void mmsGameplay$noInsert(
        ItemStack stack,
        Slot slot,
        ClickAction action,
        Player player,
        CallbackInfoReturnable<Boolean> cir
    ) {
        cir.setReturnValue(false);
    }

    @Inject(
        method = "overrideOtherStackedOnMe",
        at = @At("HEAD"),
        cancellable = true
    )
    private void mmsGameplay$noExtract(
        ItemStack stack,
        ItemStack other,
        Slot slot,
        ClickAction action,
        Player player,
        SlotAccess access,
        CallbackInfoReturnable<Boolean> cir
    ) {
        cir.setReturnValue(false);
    }

    @Inject(
        method = "isBarVisible",
        at = @At("HEAD"),
        cancellable = true
    )
    private void mmsGameplay$noBar(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(false);
    }

    @Inject(
        method = "getTooltipImage",
        at = @At("HEAD"),
        cancellable = true
    )
    private void mmsGameplay$noGrid(ItemStack stack, CallbackInfoReturnable<Optional<TooltipComponent>> cir) {
        cir.setReturnValue(Optional.empty());
    }
}
