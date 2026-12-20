package info.mudbourn.mmsgameplay.bundle;

import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

public final class BundleContainer extends SimpleContainer {

    private final ItemStack bundle;

    public BundleContainer(ItemStack bundle) {
        super(BundleRules.SLOTS);
        this.bundle = bundle;
        ItemContainerContents contents = bundle.getOrDefault(
            DataComponents.CONTAINER,
            ItemContainerContents.EMPTY
        );
        NonNullList<ItemStack> loaded = NonNullList.withSize(BundleRules.SLOTS, ItemStack.EMPTY);
        contents.copyInto(loaded);
        for (int i = 0; i < BundleRules.SLOTS; i++) {
            super.setItem(i, loaded.get(i));
        }
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return BundleRules.canHold(stack);
    }

    @Override
    public void setChanged() {
        super.setChanged();
        save();
    }

    public void save() {
        if (isEmpty()) {
            bundle.remove(DataComponents.CONTAINER);
            return;
        }

        bundle.set(
            DataComponents.CONTAINER,
            ItemContainerContents.fromItems(getItems())
        );
    }
}
