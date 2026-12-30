package info.mudbourn.mmsgameplay.combatclass;

import eu.pb4.trinkets.api.TrinketInventory;
import eu.pb4.trinkets.api.TrinketsApi;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

final class BookSlot {

    private static final String SLOT = "spell/book";

    private BookSlot() {}

    static boolean equip(ServerPlayer player, ItemStack book) {
        TrinketInventory slot = TrinketsApi.getAttachment(player).getInventory(SLOT);

        if (slot == null || slot.getContainerSize() == 0 || !slot.getItem(0).isEmpty()) return false;

        slot.setItem(
            0,
            book
        );

        return true;
    }
}
