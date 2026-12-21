package info.mudbourn.mmsgameplay.client.bestiary;

import info.mudbourn.mmsgameplay.bestiary.Drop;
import info.mudbourn.mmsgameplay.bestiary.Habitat;
import info.mudbourn.mmsgameplay.bestiary.MobEntry;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractScrollArea;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;

final class InfoPane extends AbstractScrollArea {

    private static final int HEADING = 0xFFFFD75E;
    private static final int BODY = 0xFFE0E0E0;
    private static final int FAINT = 0xFF9A9A9A;
    private static final int PADDING = 4;
    private static final int SECTION_GAP = 6;
    private static final int ITEM_INDENT = InfoLine.Item.SIZE + 4;

    private final Font font;
    private final List<InfoLine> lines = new ArrayList<>();

    InfoPane(Font font, int x, int y, int width, int height) {
        super(
            x,
            y,
            width,
            height,
            Component.empty(),
            AbstractScrollArea.defaultSettings(10)
        );

        this.font = font;
    }

    void show(MobEntry entry) {
        lines.clear();

        if (entry != null) describe(entry);

        refreshScrollAmount();
    }

    void toTop() {
        setScrollAmount(0.0);
    }

    @Override
    protected int contentHeight() {
        return lines.stream().mapToInt(InfoLine::height).sum();
    }

    @Override
    protected int scrollBarX() {
        return getRight() - scrollbarWidth();
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(
            getX() - PADDING,
            getY(),
            getRight(),
            getBottom(),
            ModelView.BACKGROUND
        );

        graphics.enableScissor(
            getX(),
            getY(),
            getRight(),
            getBottom()
        );

        int y = getY() - (int) scrollAmount();

        for (InfoLine line : lines) {
            if (y + InfoLine.Item.SIZE >= getY() && y < getBottom()) line.extract(
                graphics,
                font,
                getX(),
                y
            );

            y += line.height();
        }

        graphics.disableScissor();

        extractScrollbar(
            graphics,
            mouseX,
            mouseY
        );
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        return updateScrolling(event) || super.mouseClicked(
            event,
            doubleClick
        );
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        output.add(
            NarratedElementType.TITLE,
            getMessage()
        );
    }

    private void describe(MobEntry entry) {
        Stage stage = ClientBestiary.stage(entry);
        Component name = stage == Stage.UNKNOWN
            ? Names.text("unknown")
            : entry.type().getDescription();

        setMessage(name);

        lines.add(new InfoLine.Gap(PADDING));

        add(
            name,
            Stage.KNOWN.color(),
            0
        );

        add(
            Component.literal(Names.mod(Names.modOf(entry))),
            FAINT,
            0
        );

        if (ClientBestiary.unrestricted()) add(
            Component.literal(EntityType.getKey(entry.type()).toString()),
            FAINT,
            0
        );

        if (stage == Stage.UNKNOWN) {
            hint("hint.unknown");

            return;
        }

        add(
            entry.disposition().label(),
            entry.disposition().color(),
            0
        );

        if (stage == Stage.SEEN) {
            hint("hint.seen");

            return;
        }

        stats(entry);

        homes(entry);

        drops(entry);
    }

    private void hint(String key) {
        lines.add(new InfoLine.Gap(SECTION_GAP));

        add(
            Names.text(key),
            FAINT,
            0
        );
    }

    private void stats(MobEntry entry) {
        lines.add(new InfoLine.Gap(SECTION_GAP));

        stat(
            "health",
            entry.health()
        );

        if (entry.damage() > 0.0F) stat(
            "damage",
            entry.damage()
        );

        if (entry.armor() > 0.0F) stat(
            "armor",
            entry.armor()
        );

        add(
            Names.text(
                "kills",
                ClientBestiary.kills(entry)
            ),
            BODY,
            0
        );
    }

    private void stat(String key, float value) {
        add(
            Names.text(
                key,
                value == Math.round(value)
                    ? Integer.toString(Math.round(value))
                    : String.format(
                        Locale.ROOT,
                        "%.1f",
                        value
                    )
            ),
            BODY,
            0
        );
    }

    private void homes(MobEntry entry) {
        heading("found");

        if (entry.habitats().isEmpty() && entry.structures().isEmpty()) add(
            Names.text("found.none"),
            FAINT,
            0
        );

        for (Habitat habitat : entry.habitats()) home(habitat);

        if (entry.structures().isEmpty()) return;

        add(
            Names.text("found.structures"),
            BODY,
            0
        );

        add(
            Component.literal(
                entry
                    .structures()
                    .stream()
                    .map(Names::place)
                    .distinct()
                    .sorted()
                    .collect(Collectors.joining(", "))
            ),
            FAINT,
            4
        );
    }

    private void home(Habitat habitat) {
        String dimension = Names.place(habitat.dimension());

        if (habitat.biomes().size() == habitat.biomeCount()) {
            add(
                Names.text(
                    "found.everywhere",
                    dimension
                ),
                BODY,
                0
            );

            return;
        }

        add(
            Names.text(
                "found.biomes",
                dimension,
                habitat.biomes().size(),
                habitat.biomeCount()
            ),
            BODY,
            0
        );

        add(
            Component.literal(
                habitat
                    .biomes()
                    .stream()
                    .map(Names::biome)
                    .distinct()
                    .sorted()
                    .collect(Collectors.joining(", "))
            ),
            FAINT,
            4
        );
    }

    private void drops(MobEntry entry) {
        heading("drops");

        if (entry.drops().isEmpty()) add(
            Names.text("drops.none"),
            FAINT,
            0
        );

        for (Drop drop : entry.drops()) drop(drop);
    }

    private void drop(Drop drop) {
        int before = contentHeight();

        lines.add(new InfoLine.Item(drop));

        add(
            Names.text(
                "drops.item",
                amount(drop),
                drop.choices().size() == 1
                    ? new ItemStack(drop.choices().getFirst()).getHoverName()
                    : Names.text(
                        "drops.choice",
                        drop.choices().size()
                    )
            ),
            BODY,
            ITEM_INDENT
        );

        if (drop.needs(Drop.PLAYER_KILL)) limit("player_kill");
        if (drop.needs(Drop.CHANCE)) limit("chance");
        if (drop.needs(Drop.SPECIAL)) limit("special");

        lines.add(new InfoLine.Gap(Math.max(
            2,
            InfoLine.Item.SIZE + 2 - (contentHeight() - before)
        )));
    }

    private void limit(String key) {
        add(
            Names.text("drops." + key),
            FAINT,
            ITEM_INDENT
        );
    }

    private static String amount(Drop drop) {
        int min = Math.max(
            0,
            drop.min()
        );

        return min == drop.max()
            ? Integer.toString(min)
            : min + "-" + drop.max();
    }

    private void heading(String key) {
        lines.add(new InfoLine.Gap(SECTION_GAP));

        add(
            Names.text(key),
            HEADING,
            0
        );
    }

    private void add(Component text, int color, int indent) {
        for (FormattedCharSequence line : font.split(
            text,
            width - scrollbarWidth() - 4 - indent
        )) lines.add(
            new InfoLine.Indented(
                new InfoLine.Text(
                    line,
                    color
                ),
                indent
            )
        );
    }
}
