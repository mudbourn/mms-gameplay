package info.mudbourn.mmsgameplay.bundle;

import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.ItemContainerContents;

public final class BundleRules {

    public static final int SLOTS = 9;

    private BundleRules() {}

    public static boolean isBundle(ItemStack stack) {
        return !stack.isEmpty() && stack.is(ItemTags.BUNDLES);
    }

    public static boolean canHold(ItemStack stack) {
        if (stack.isEmpty()) {
            return true;
        }

        if (stack.is(ItemTags.BUNDLES) || stack.is(ItemTags.SHULKER_BOXES)) {
            return false;
        }

        ItemContainerContents container = stack.get(DataComponents.CONTAINER);
        if (container != null && container.nonEmptyItemCopyStream().findAny().isPresent()) {
            return false;
        }

        BundleContents bundle = stack.get(DataComponents.BUNDLE_CONTENTS);
        return bundle == null || bundle.isEmpty();
    }
}
