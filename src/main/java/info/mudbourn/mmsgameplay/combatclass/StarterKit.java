package info.mudbourn.mmsgameplay.combatclass;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

final class StarterKit {

    private static final boolean SPELLS = FabricLoader.getInstance().isModLoaded("spell_engine");
    private static final boolean TRINKETS = FabricLoader.getInstance().isModLoaded("trinkets");

    private StarterKit() {}

    static List<ItemStack> preview(ServerPlayer player, CombatClass.Option option) {
        List<ItemStack> kit = new ArrayList<>();

        for (CombatClass.Piece piece : option.items()) {
            ItemStack stack = piece.stack();

            if (!stack.isEmpty()) kit.add(stack);
        }

        ItemStack book = book(
            player,
            option
        );

        if (!book.isEmpty()) kit.add(book);

        return kit;
    }

    static void give(ServerPlayer player, CombatClass.Option option) {
        for (CombatClass.Piece piece : option.items()) {
            ItemStack stack = piece.stack();

            if (stack.isEmpty()) continue;

            EquipmentSlot slot = piece.slot().orElse(null);

            if (slot != null && player.getItemBySlot(slot).isEmpty()) {
                player.setItemSlot(
                    slot,
                    stack
                );
            } else {
                player.getInventory().placeItemBackInInventory(
                    stack,
                    Prediction.SERVER_ONLY
                );
            }
        }

        ItemStack book = book(
            player,
            option
        );

        if (book.isEmpty()) return;

        if (TRINKETS && BookSlot.equip(
            player,
            book
        )) return;

        player.getInventory().placeItemBackInInventory(
            book,
            Prediction.SERVER_ONLY
        );
    }

    private static ItemStack book(ServerPlayer player, CombatClass.Option option) {
        if (!SPELLS || option.book().isEmpty()) return ItemStack.EMPTY;

        return SpellBooks.create(
            player.level(),
            option.book().get()
        );
    }
}
