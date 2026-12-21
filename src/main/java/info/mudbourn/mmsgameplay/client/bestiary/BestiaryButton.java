package info.mudbourn.mmsgameplay.client.bestiary;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class BestiaryButton extends Button {

    private static final boolean TAB_ART = FabricLoader.getInstance().isModLoaded("trashslot");
    private static final Identifier HIGHLIGHT_BACK = Identifier.withDefaultNamespace("container/slot_highlight_back");
    private static final Identifier HIGHLIGHT_FRONT = Identifier.withDefaultNamespace("container/slot_highlight_front");
    private static final int HIGHLIGHT_SIZE = 24;
    private static final int HIGHLIGHT_OFFSET = 4;
    private final ItemStack icon = new ItemStack(Items.SPYGLASS);
    private final Dock dock;

    public BestiaryButton(Dock dock, int slotX, int slotY) {
        super(
            slotX - dock.slotX,
            slotY - dock.slotY,
            dock.width,
            dock.height,
            Names.text("title"),
            button -> open(),
            DEFAULT_NARRATION
        );

        this.dock = dock;

        setTooltip(Tooltip.create(Names.text("title")));
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        if (TAB_ART) {
            graphics.blitSprite(
                RenderPipelines.GUI_TEXTURED,
                dock.sprite,
                getX(),
                getY(),
                width,
                height
            );
        } else {
            extractDefaultSprite(graphics);
        }

        highlight(
            graphics,
            HIGHLIGHT_BACK
        );

        graphics.item(
            icon,
            getX() + dock.slotX,
            getY() + dock.slotY
        );

        highlight(
            graphics,
            HIGHLIGHT_FRONT
        );
    }

    private void highlight(GuiGraphicsExtractor graphics, Identifier sprite) {
        if (!isHoveredOrFocused()) return;

        graphics.blitSprite(
            RenderPipelines.GUI_TEXTURED,
            sprite,
            getX() + dock.slotX - HIGHLIGHT_OFFSET,
            getY() + dock.slotY - HIGHLIGHT_OFFSET,
            HIGHLIGHT_SIZE,
            HIGHLIGHT_SIZE
        );
    }

    private static void open() {
        Minecraft minecraft = Minecraft.getInstance();

        minecraft.player.closeContainer();

        minecraft.gui.setScreen(new BestiaryScreen());
    }
}
