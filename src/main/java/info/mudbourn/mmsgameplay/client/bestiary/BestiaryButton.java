package info.mudbourn.mmsgameplay.client.bestiary;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class BestiaryButton extends Button {

    private static final int WIDTH = 20;
    private static final int HEIGHT = 18;
    private final ItemStack icon = new ItemStack(Items.SPYGLASS);

    public BestiaryButton(int x, int y) {
        super(
            x,
            y,
            WIDTH,
            HEIGHT,
            Names.text("title"),
            button -> open(),
            DEFAULT_NARRATION
        );

        setTooltip(Tooltip.create(Names.text("title")));
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        extractDefaultSprite(graphics);

        graphics.item(
            icon,
            getX() + 2,
            getY() + 1
        );
    }

    private static void open() {
        Minecraft minecraft = Minecraft.getInstance();

        minecraft.player.closeContainer();

        minecraft.gui.setScreen(new BestiaryScreen());
    }
}
