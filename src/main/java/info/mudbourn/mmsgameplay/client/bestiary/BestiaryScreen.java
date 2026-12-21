package info.mudbourn.mmsgameplay.client.bestiary;

import info.mudbourn.mmsgameplay.bestiary.Disposition;
import info.mudbourn.mmsgameplay.bestiary.MobEntry;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;

public final class BestiaryScreen extends Screen {

    private static final int MAX_WIDTH = 520;
    private static final int MARGIN = 8;
    private static final int GAP = 4;
    private static final int CONTROL_HEIGHT = 18;
    private static final int FILTER_TOP = 20;
    private static final int BODY_TOP = FILTER_TOP + CONTROL_HEIGHT + GAP;
    private static final int FOOTER_HEIGHT = 28;
    private static final int DONE_WIDTH = 100;
    private static final int TEXT_COLOR = 0xFFFFFFFF;
    private static final int FAINT_COLOR = 0xFFA0A0A0;

    private final BestiaryFilter filter = new BestiaryFilter();
    private int left;
    private int panelWidth;
    private int shownEntries = -1;
    private EntityType<?> selected;
    private BestiaryList list;
    private ModelView model;
    private InfoPane info;

    public BestiaryScreen() {
        super(Names.text("title"));

        ClientBestiary.request();
    }

    void refresh() {
        if (shownEntries == ClientBestiary.entries().size()) fill();
        else rebuildWidgets();
    }

    @Override
    protected void init() {
        shownEntries = ClientBestiary.entries().size();
        panelWidth = Math.min(
            width - MARGIN * 2,
            MAX_WIDTH
        );
        left = (width - panelWidth) / 2;

        addFilters();

        addPanes();

        addRenderableWidget(
            Button
                .builder(
                    CommonComponents.GUI_DONE,
                    button -> onClose()
                )
                .bounds(
                    (width - DONE_WIDTH) / 2,
                    height - FOOTER_HEIGHT + GAP,
                    DONE_WIDTH,
                    20
                )
                .build()
        );

        fill();
    }

    private void addFilters() {
        int slot = (panelWidth - GAP * 3) / 4;
        EditBox search = new EditBox(
            font,
            left,
            FILTER_TOP,
            slot,
            CONTROL_HEIGHT,
            Names.text("search")
        );

        search.setHint(Names.text("search"));

        search.setValue(filter.search);

        search.setResponder(value -> {
            filter.search = value;

            fill();
        });

        addRenderableWidget(search);

        addCycle(
            1,
            slot,
            BestiaryFilter.mods(),
            filter.mod,
            mod -> mod
                .<Component>map(namespace -> Component.literal(Names.mod(namespace)))
                .orElse(Names.text("filter.any_mod")),
            value -> filter.mod = value
        );

        addCycle(
            2,
            slot,
            BestiaryFilter.dispositions(),
            filter.disposition,
            disposition -> disposition
                .map(Disposition::label)
                .orElse(Names.text("filter.any_mood")),
            value -> filter.disposition = value
        );

        addCycle(
            3,
            slot,
            List.of(BestiaryFilter.Found.values()),
            filter.found,
            BestiaryFilter.Found::label,
            value -> filter.found = value
        );
    }

    private <T> void addCycle(
        int column,
        int slot,
        List<T> values,
        T value,
        Function<T, Component> label,
        Consumer<T> onChange
    ) {
        addRenderableWidget(
            CycleButton
                .builder(
                    label,
                    value
                )
                .withValues(values)
                .displayOnlyValue()
                .create(
                    left + column * (slot + GAP),
                    FILTER_TOP,
                    slot,
                    CONTROL_HEIGHT,
                    Component.empty(),
                    (button, changed) -> {
                        onChange.accept(changed);

                        fill();
                    }
                )
        );
    }

    private void addPanes() {
        int bodyHeight = height - BODY_TOP - FOOTER_HEIGHT;
        int listWidth = panelWidth * 30 / 100;
        int modelWidth = panelWidth * 32 / 100;
        int modelLeft = left + listWidth + GAP * 2;
        int infoLeft = modelLeft + modelWidth + GAP * 2;

        model = new ModelView(
            modelLeft,
            BODY_TOP,
            modelWidth,
            bodyHeight
        );

        info = new InfoPane(
            font,
            infoLeft,
            BODY_TOP,
            left + panelWidth - infoLeft,
            bodyHeight
        );

        list = new BestiaryList(
            minecraft,
            listWidth,
            bodyHeight,
            left,
            BODY_TOP,
            this::select
        );

        addRenderableWidget(list);

        addRenderableWidget(model);

        addRenderableWidget(info);
    }

    private void fill() {
        list.show(
            filter.apply(),
            selected
        );
    }

    private void select(MobEntry entry) {
        EntityType<?> type = entry == null ? null : entry.type();

        model.show(entry);

        info.show(entry);

        if (type != selected) info.toTop();

        selected = type;
    }

    @Override
    public void tick() {
        model.tick();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(
            graphics,
            mouseX,
            mouseY,
            partialTick
        );

        List<MobEntry> entries = ClientBestiary.entries();
        Component count = Names.text(
            "count",
            entries.stream().filter(ClientBestiary::discovered).count(),
            entries.size()
        );

        graphics.text(
            font,
            title,
            left,
            7,
            TEXT_COLOR,
            true
        );

        graphics.text(
            font,
            count,
            left + panelWidth - font.width(count),
            7,
            FAINT_COLOR,
            true
        );
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(new InventoryScreen(minecraft.player));
    }
}
