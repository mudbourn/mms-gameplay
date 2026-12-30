package info.mudbourn.mmsgameplay.client.combatclass;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

final class IconButton extends Button {

    private static final int ICON = 16;
    private static final int PADDING = 6;
    private static final int TEXT = 0xFFFFFFFF;
    private static final int CHOSEN = 0xFFFFD75E;

    private final ItemStack icon;
    private final boolean chosen;

    IconButton(
        int x,
        int y,
        int width,
        int height,
        Component name,
        Component description,
        ItemStack icon,
        boolean chosen,
        OnPress press
    ) {
        super(
            x,
            y,
            width,
            height,
            name,
            press,
            DEFAULT_NARRATION
        );

        this.icon = icon;
        this.chosen = chosen;

        setTooltip(Tooltip.create(description));
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        extractDefaultSprite(graphics);

        graphics.item(
            icon,
            getX() + PADDING,
            getY() + (height - ICON) / 2
        );

        graphics.text(
            Minecraft.getInstance().font,
            getMessage(),
            getX() + PADDING * 2 + ICON,
            getY() + (height - Minecraft.getInstance().font.lineHeight) / 2 + 1,
            chosen ? CHOSEN : TEXT,
            true
        );
    }
}
