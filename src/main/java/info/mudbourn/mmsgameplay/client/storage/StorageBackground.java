package info.mudbourn.mmsgameplay.client.storage;

import info.mudbourn.mmsgameplay.storage.StorageRows;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

public final class StorageBackground {

    public static final int WIDTH = 176;

    public static final int HEIGHT = 166;

    private static final Identifier PANEL = Identifier.withDefaultNamespace("textures/gui/container/horse.png");

    private static final Identifier SLOT = Identifier.withDefaultNamespace("container/slot");

    private static final int TEXTURE_SIZE = 256;

    private static final int SPLIT = 72;

    private static final int FILLER = 10;

    private StorageBackground() {}

    public static void draw(GuiGraphicsExtractor graphics, int left, int top, int slots) {
        int extra = StorageRows.extraHeight(slots);

        slice(graphics, left, top, 0, SPLIT);

        for (int drawn = 0; drawn < extra; drawn += FILLER) {
            slice(
                graphics,
                left,
                top + SPLIT + drawn,
                SPLIT,
                Math.min(FILLER, extra - drawn)
            );
        }

        slice(
            graphics,
            left,
            top + SPLIT + extra,
            SPLIT,
            HEIGHT - SPLIT
        );

        for (int slot = 0; slot < slots; slot++) {
            drawSlot(
                graphics,
                left + StorageRows.x(slot, slots),
                top + StorageRows.y(slot)
            );
        }
    }

    public static void drawSlot(GuiGraphicsExtractor graphics, int x, int y) {
        graphics.blitSprite(
            RenderPipelines.GUI_TEXTURED,
            SLOT,
            x - 1,
            y - 1,
            StorageRows.SLOT_SIZE,
            StorageRows.SLOT_SIZE
        );
    }

    private static void slice(GuiGraphicsExtractor graphics, int left, int top, int from, int height) {
        graphics.blit(
            RenderPipelines.GUI_TEXTURED,
            PANEL,
            left,
            top,
            0.0F,
            from,
            WIDTH,
            height,
            TEXTURE_SIZE,
            TEXTURE_SIZE
        );
    }
}
