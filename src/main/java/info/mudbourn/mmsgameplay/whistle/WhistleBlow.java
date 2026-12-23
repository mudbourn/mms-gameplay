package info.mudbourn.mmsgameplay.whistle;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

final class WhistleBlow {

    private final ItemStack whistle;

    private boolean paid;

    WhistleBlow(ItemStack whistle) {
        this.whistle = whistle;
    }

    void pay(ServerPlayer player) {
        if (paid) {
            return;
        }

        paid = true;

        ItemStack stack = findWhistle(player.getInventory());
        if (stack.isEmpty()) {
            return;
        }

        player.awardStat(Stats.ITEM_USED.get(stack.getItem()));

        stack.hurtAndBreak(
            1,
            player.level(),
            player,
            item -> {}
        );
    }

    private ItemStack findWhistle(Inventory inventory) {
        ItemStack found = ItemStack.EMPTY;

        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack == whistle) {
                return stack;
            }

            if (found.isEmpty() && stack.getItem() instanceof MountWhistleItem) {
                found = stack;
            }
        }

        return found;
    }
}
