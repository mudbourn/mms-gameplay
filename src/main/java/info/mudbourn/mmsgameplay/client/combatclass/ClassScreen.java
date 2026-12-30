package info.mudbourn.mmsgameplay.client.combatclass;

import info.mudbourn.mmsgameplay.combatclass.ClassMenu;
import info.mudbourn.mmsgameplay.combatclass.ClassPick;
import java.util.List;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

final class ClassScreen extends Screen {

    private static final int COLUMNS = 3;
    private static final int CARD_WIDTH = 128;
    private static final int CARD_HEIGHT = 28;
    private static final int GAP = 4;
    private static final int GRID_WIDTH = COLUMNS * CARD_WIDTH + (COLUMNS - 1) * GAP;
    private static final int PAGE_HEIGHT = 224;
    private static final int BUTTON_WIDTH = 100;
    private static final int BUTTON_HEIGHT = 20;
    private static final int WEAPON_WIDTH = 56;
    private static final int LINE = 10;
    private static final int SLOT = 18;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int GRAY = 0xFFB0B0B0;
    private static final int GOLD = 0xFFFFD75E;

    private final ClassMenu menu;
    private final ClassMenu.Entry entry;
    private final ClassMenu.Choice choice;
    private final boolean staff;
    private final boolean picked;

    private ClassScreen(ClassMenu menu, ClassMenu.Entry entry, ClassMenu.Choice choice, boolean staff) {
        super(ClassText.menu(menu.picked().isPresent() ? "title.picked" : "title"));

        this.menu = menu;
        this.entry = entry;
        this.choice = choice;
        this.staff = staff && choice != null && choice.staff().isPresent();
        this.picked = menu.picked().isPresent();
    }

    static ClassScreen open(ClassMenu menu) {
        ClassPick pick = menu.picked().orElse(null);

        if (pick == null) return new ClassScreen(
            menu,
            null,
            null,
            false
        );

        for (ClassMenu.Entry entry : menu.classes()) {
            if (!entry.id().equals(pick.combatClass())) continue;

            for (ClassMenu.Choice choice : entry.choices()) {
                if (choice.id().equals(pick.option())) return new ClassScreen(
                    menu,
                    entry,
                    choice,
                    pick.staff()
                );
            }
        }

        return new ClassScreen(
            menu,
            null,
            null,
            false
        );
    }

    @Override
    protected void init() {
        if (entry == null) {
            classCards();
        } else if (!picked) {
            optionCards();

            if (choice.staff().isPresent()) weaponButtons();
        }

        footer();
    }

    private void classCards() {
        for (int index = 0; index < menu.classes().size(); index++) {
            ClassMenu.Entry shown = menu.classes().get(index);

            Button card = new IconButton(
                cardX(index),
                top() + LINE * 5 + index / COLUMNS * (CARD_HEIGHT + GAP),
                CARD_WIDTH,
                CARD_HEIGHT,
                ClassText.of(shown.id()),
                ClassText.of(shown.id() + ".description"),
                shown.icon(),
                false,
                button -> minecraft.gui.setScreen(new ClassScreen(
                    menu,
                    shown,
                    shown.choices().getFirst(),
                    false
                ))
            );

            card.active = !picked;

            addRenderableWidget(card);
        }
    }

    private void optionCards() {
        for (int index = 0; index < entry.choices().size(); index++) {
            ClassMenu.Choice shown = entry.choices().get(index);
            String key = entry.id() + "." + shown.id();

            addRenderableWidget(new IconButton(
                cardX(index),
                top() + LINE * 5 + index / COLUMNS * (CARD_HEIGHT + GAP),
                CARD_WIDTH,
                CARD_HEIGHT,
                ClassText.of(key),
                ClassText.of(key + ".description"),
                shown.icon(),
                shown == choice,
                button -> minecraft.gui.setScreen(new ClassScreen(
                    menu,
                    entry,
                    shown,
                    staff
                ))
            ));
        }
    }

    private void weaponButtons() {
        weaponButton(
            "wand",
            left() + GRID_WIDTH - WEAPON_WIDTH * 2 - GAP,
            false
        );

        weaponButton(
            "staff",
            left() + GRID_WIDTH - WEAPON_WIDTH,
            true
        );
    }

    private void weaponButton(String key, int x, boolean held) {
        Button button = Button
            .builder(
                ClassText.menu(key),
                pressed -> minecraft.gui.setScreen(new ClassScreen(
                    menu,
                    entry,
                    choice,
                    held
                ))
            )
            .bounds(
                x,
                kitY(),
                WEAPON_WIDTH,
                SLOT
            )
            .build();

        button.active = held != staff;

        addRenderableWidget(button);
    }

    private void footer() {
        int y = top() + PAGE_HEIGHT - BUTTON_HEIGHT;

        if (picked) {
            addRenderableWidget(Button
                .builder(
                    CommonComponents.GUI_DONE,
                    button -> onClose()
                )
                .bounds(
                    (width - BUTTON_WIDTH) / 2,
                    y,
                    BUTTON_WIDTH,
                    BUTTON_HEIGHT
                )
                .build());

            return;
        }

        if (entry == null) return;

        addRenderableWidget(Button
            .builder(
                CommonComponents.GUI_BACK,
                button -> minecraft.gui.setScreen(new ClassScreen(
                    menu,
                    null,
                    null,
                    false
                ))
            )
            .bounds(
                width / 2 - BUTTON_WIDTH - GAP / 2,
                y,
                BUTTON_WIDTH,
                BUTTON_HEIGHT
            )
            .build());

        addRenderableWidget(Button
            .builder(
                ClassText.menu("confirm"),
                button -> confirm()
            )
            .bounds(
                width / 2 + GAP / 2,
                y,
                BUTTON_WIDTH,
                BUTTON_HEIGHT
            )
            .build());
    }

    private void confirm() {
        ClassClient.settled();

        ClientPlayNetworking.send(new ClassPick(
            entry.id(),
            choice.id(),
            staff
        ));

        onClose();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(
            graphics,
            mouseX,
            mouseY,
            partialTick
        );

        graphics.centeredText(
            font,
            entry == null ? title : ClassText.of(entry.id()),
            width / 2,
            top(),
            entry == null ? WHITE : GOLD
        );

        paragraph(
            graphics,
            entry == null ? ClassText.menu("intro") : ClassText.of(entry.id() + ".description"),
            top() + LINE + GAP,
            GRAY
        );

        if (entry != null) details(
            graphics,
            mouseX,
            mouseY
        );
    }

    private void details(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        ClassMenu.Gear gear = staff ? choice.staff().orElseThrow() : choice.gear();

        paragraph(
            graphics,
            ClassText.of(entry.id() + ".buff"),
            detailsY(),
            GOLD
        );

        row(
            graphics,
            ClassText.menu("kit"),
            gear.kit(),
            kitY(),
            mouseX,
            mouseY
        );

        row(
            graphics,
            ClassText.menu("tiers"),
            gear.tiers(),
            kitY() + SLOT + LINE + GAP,
            mouseX,
            mouseY
        );
    }

    private void row(
        GuiGraphicsExtractor graphics,
        Component label,
        List<ItemStack> items,
        int y,
        int mouseX,
        int mouseY
    ) {
        graphics.text(
            font,
            label,
            left(),
            y + (SLOT - font.lineHeight) / 2,
            WHITE,
            true
        );

        for (int index = 0; index < items.size(); index++) {
            ItemStack stack = items.get(index);
            int x = left() + CARD_WIDTH + index * SLOT;

            graphics.item(
                stack,
                x,
                y
            );

            graphics.itemDecorations(
                font,
                stack,
                x,
                y
            );

            if (mouseX < x || mouseX >= x + SLOT || mouseY < y || mouseY >= y + SLOT) continue;

            graphics.setTooltipForNextFrame(
                font,
                stack,
                mouseX,
                mouseY
            );
        }
    }

    private void paragraph(GuiGraphicsExtractor graphics, Component text, int y, int color) {
        List<FormattedCharSequence> lines = font.split(
            text,
            GRID_WIDTH
        );

        for (int index = 0; index < lines.size(); index++) graphics.centeredText(
            font,
            lines.get(index),
            width / 2,
            y + index * LINE,
            color
        );
    }

    private int cardX(int index) {
        return left() + index % COLUMNS * (CARD_WIDTH + GAP);
    }

    private int detailsY() {
        return top() + LINE * 5 + 2 * (CARD_HEIGHT + GAP) + GAP;
    }

    private int kitY() {
        return detailsY() + LINE + GAP;
    }

    private int left() {
        return (width - GRID_WIDTH) / 2;
    }

    private int top() {
        return Math.max(
            GAP,
            (height - PAGE_HEIGHT) / 2
        );
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return picked;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
