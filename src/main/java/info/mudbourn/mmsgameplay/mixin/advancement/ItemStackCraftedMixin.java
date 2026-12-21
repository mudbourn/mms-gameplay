package info.mudbourn.mmsgameplay.mixin.advancement;

import info.mudbourn.mmsgameplay.advancement.DishBook;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemStack.class)
public abstract class ItemStackCraftedMixin {

    @Inject(
        method = "onCraftedBy",
        at = @At("HEAD")
    )
    private void mmsGameplay$recordDish(
        Player player,
        int count,
        CallbackInfo ci
    ) {
        if (player instanceof ServerPlayer cook) {
            DishBook.record(
                cook,
                (ItemStack) (Object) this
            );
        }
    }
}
