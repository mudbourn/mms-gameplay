package info.mudbourn.mmsgameplay.bundle;

import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.ItemContainerContents;

public final class BundleConversion {

    private BundleConversion() {}

    public static void convert(ServerPlayer player, ItemStack bundle) {
        if (!BundleRules.isBundle(bundle)) {
            return;
        }

        BundleContents old = bundle.get(DataComponents.BUNDLE_CONTENTS);
        if (old == null || old.isEmpty()) {
            return;
        }

        NonNullList<ItemStack> slots = NonNullList.withSize(BundleRules.SLOTS, ItemStack.EMPTY);
        bundle.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(slots);

        for (ItemStackTemplate template : old.items()) {
            ItemStack stack = template.create();
            if (!BundleRules.canHold(stack)) {
                give(player, stack);
                continue;
            }

            ItemStack rest = merge(slots, stack);
            if (!rest.isEmpty()) {
                give(player, rest);
            }
        }

        bundle.set(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY);
        if (slots.stream().allMatch(ItemStack::isEmpty)) {
            bundle.remove(DataComponents.CONTAINER);
        } else {
            bundle.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(slots));
        }
    }

    public static void convertInventory(ServerPlayer player) {
        for (ItemStack stack : player.getInventory().getNonEquipmentItems()) {
            convert(player, stack);
        }

        convert(player, player.getOffhandItem());
    }

    private static ItemStack merge(NonNullList<ItemStack> slots, ItemStack stack) {
        for (int i = 0; i < slots.size() && !stack.isEmpty(); i++) {
            ItemStack existing = slots.get(i);
            if (existing.isEmpty() || !ItemStack.isSameItemSameComponents(existing, stack)) {
                continue;
            }

            int room = existing.getMaxStackSize() - existing.getCount();
            if (room > 0) {
                int moved = Math.min(room, stack.getCount());
                existing.grow(moved);
                stack.shrink(moved);
            }
        }

        for (int i = 0; i < slots.size() && !stack.isEmpty(); i++) {
            if (slots.get(i).isEmpty()) {
                slots.set(i, stack.split(stack.getMaxStackSize()));
            }
        }

        return stack;
    }

    private static void give(ServerPlayer player, ItemStack stack) {
        player.getInventory().placeItemBackInInventory(stack, Prediction.SERVER_ONLY);
    }
}
