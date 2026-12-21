package info.mudbourn.mmsgameplay.bundle;

import info.mudbourn.mmsgameplay.advancement.ToolAdvancements;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.DispenserMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class BundleMenu extends DispenserMenu {

    private static final int OFFHAND_BUTTON = 40;

    private final ItemStack bundle;

    private final InteractionHand hand;

    private final BundleContainer container;

    public BundleMenu(
        int id,
        Inventory inventory,
        BundleContainer container,
        ItemStack bundle,
        InteractionHand hand
    ) {
        super(id, inventory, container);
        this.bundle = bundle;
        this.hand = hand;
        this.container = container;
    }

    @Override
    public boolean stillValid(Player player) {
        return BundleRules.isBundle(bundle) && player.getItemInHand(hand) == bundle;
    }

    @Override
    public void clicked(int slotId, int button, ContainerInput input, Player player) {
        if (slotId >= 0 && slotId < slots.size()) {
            Slot slot = slots.get(slotId);
            if (slot.getItem() == bundle) {
                return;
            }
        }

        if (input == ContainerInput.SWAP && holdsBundle(player, button)) {
            return;
        }

        super.clicked(slotId, button, input, player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index >= 0 && index < slots.size() && slots.get(index).getItem() == bundle) {
            return ItemStack.EMPTY;
        }

        return super.quickMoveStack(player, index);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        container.save();

        if (player instanceof ServerPlayer packer && container.getItems().stream().noneMatch(ItemStack::isEmpty)) {
            ToolAdvancements.FULL_BUNDLE.grant(packer);
        }
    }

    private boolean holdsBundle(Player player, int button) {
        if (button == OFFHAND_BUTTON) {
            return player.getOffhandItem() == bundle;
        }

        if (button >= 0 && button < Inventory.getSelectionSize()) {
            return player.getInventory().getItem(button) == bundle;
        }

        return false;
    }
}
