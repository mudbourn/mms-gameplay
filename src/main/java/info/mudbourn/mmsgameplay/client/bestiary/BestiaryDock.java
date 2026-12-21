package info.mudbourn.mmsgameplay.client.bestiary;

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;

public final class BestiaryDock {

    private static final int INVENTORY_WIDTH = 176;
    private static final int INVENTORY_HEIGHT = 166;
    private static final int CREATIVE_WIDTH = 195;
    private static final int CREATIVE_HEIGHT = 136;
    private static final int RIGHT_INSET = 24;
    private static final int TOP_INSET = 7;
    private static final int OUTSET = 15;

    private BestiaryDock() {}

    public static void register() {
        ScreenEvents.AFTER_INIT.register((minecraft, screen, width, height) -> {
            if (screen instanceof InventoryScreen) {
                add(
                    screen,
                    Dock.TOP_RIGHT,
                    (width + INVENTORY_WIDTH) / 2 - RIGHT_INSET,
                    (height - INVENTORY_HEIGHT) / 2 - OUTSET
                );
            }

            if (screen instanceof CreativeModeInventoryScreen) {
                add(
                    screen,
                    Dock.LEFT_TOP,
                    (width - CREATIVE_WIDTH) / 2 - OUTSET,
                    (height - CREATIVE_HEIGHT) / 2 + TOP_INSET
                );
            }
        });
    }

    private static void add(Screen screen, Dock dock, int slotX, int slotY) {
        Screens.getWidgets(screen).add(new BestiaryButton(
            dock,
            slotX,
            slotY
        ));
    }
}
