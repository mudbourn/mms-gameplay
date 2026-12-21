package info.mudbourn.mmsgameplay.client.bestiary;

import info.mudbourn.mmsgameplay.bestiary.MobEntry;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;

final class BestiaryList extends ObjectSelectionList<BestiaryList.Row> {

    private static final int ROW_HEIGHT = 14;
    private static final int SCROLLBAR_GAP = 8;

    private final Consumer<MobEntry> onSelect;

    BestiaryList(Minecraft minecraft, int width, int height, int x, int y, Consumer<MobEntry> onSelect) {
        super(
            minecraft,
            width,
            height,
            y,
            ROW_HEIGHT
        );

        this.onSelect = onSelect;

        setX(x);
    }

    void show(List<MobEntry> entries, EntityType<?> selected) {
        clearEntries();

        for (MobEntry entry : entries) addEntry(new Row(entry));

        children()
            .stream()
            .filter(row -> row.entry.type() == selected)
            .findFirst()
            .or(() -> children().stream().findFirst())
            .ifPresentOrElse(
                this::setSelected,
                () -> setSelected(null)
            );

        refreshScrollAmount();
    }

    @Override
    public void setSelected(Row row) {
        super.setSelected(row);

        onSelect.accept(row == null ? null : row.entry);
    }

    @Override
    public int getRowWidth() {
        return width - SCROLLBAR_GAP - 4;
    }

    @Override
    public int getRowLeft() {
        return getX() + 2;
    }

    @Override
    protected int scrollBarX() {
        return getRight() - scrollbarWidth();
    }

    final class Row extends ObjectSelectionList.Entry<Row> {

        private final MobEntry entry;
        private final Stage stage;
        private final Component name;

        private Row(MobEntry entry) {
            this.entry = entry;
            this.stage = ClientBestiary.stage(entry);
            this.name = stage == Stage.UNKNOWN
                ? Names.text("unknown")
                : entry.type().getDescription();
        }

        @Override
        public Component getNarration() {
            return name;
        }

        @Override
        public void extractContent(
            GuiGraphicsExtractor graphics,
            int mouseX,
            int mouseY,
            boolean hovered,
            float partialTick
        ) {
            int left = getContentX();
            int top = getContentYMiddle() - minecraft.font.lineHeight / 2;

            if (stage != Stage.UNKNOWN) graphics.fill(
                left,
                top,
                left + 2,
                top + 8,
                entry.disposition().color()
            );

            graphics.enableScissor(
                left,
                getContentY(),
                getContentRight(),
                getContentBottom()
            );

            graphics.text(
                minecraft.font,
                name,
                left + 6,
                top,
                stage.color(),
                false
            );

            graphics.disableScissor();
        }
    }
}
