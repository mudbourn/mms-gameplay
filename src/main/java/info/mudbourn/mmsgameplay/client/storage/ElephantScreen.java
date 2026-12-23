package info.mudbourn.mmsgameplay.client.storage;

import info.mudbourn.mmsgameplay.storage.ElephantMenu;
import info.mudbourn.mmsgameplay.storage.StorageRows;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class ElephantScreen extends AbstractContainerScreen<ElephantMenu> {

    private static final int GEAR_SLOTS = 2;

    private static final int MODEL_SIZE = 10;

    private static final float MODEL_OFFSET = 0.0625F;

    public ElephantScreen(ElephantMenu menu, Inventory inventory, Component title) {
        super(
            menu,
            inventory,
            title,
            StorageBackground.WIDTH,
            StorageBackground.HEIGHT + StorageRows.extraHeight(menu.slotCount())
        );
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);

        StorageBackground.draw(
            graphics,
            leftPos,
            topPos,
            menu.slotCount()
        );

        for (int slot = 0; slot < GEAR_SLOTS; slot++) {
            StorageBackground.drawSlot(
                graphics,
                leftPos + menu.getSlot(slot).x,
                topPos + menu.getSlot(slot).y
            );
        }

        if (menu.elephant() != null) {
            InventoryScreen.extractEntityInInventoryFollowsMouse(
                graphics,
                leftPos + 26,
                topPos + 18,
                leftPos + 78,
                topPos + 70,
                MODEL_SIZE,
                MODEL_OFFSET,
                mouseX,
                mouseY,
                menu.elephant()
            );
        }
    }
}
