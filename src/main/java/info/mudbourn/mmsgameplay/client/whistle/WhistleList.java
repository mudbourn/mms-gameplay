package info.mudbourn.mmsgameplay.client.whistle;

import info.mudbourn.mmsgameplay.whistle.MountList;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

final class WhistleList extends ObjectSelectionList<WhistleList.Row> {

    private static final int ROW_HEIGHT = 26;

    private static final int SCROLLBAR_GAP = 12;

    private static final int NAME_COLOR = 0xFFFFFFFF;

    private static final int FAINT_COLOR = 0xFFA0A0A0;

    private static final int DISABLED_COLOR = 0xFF707070;

    private final Consumer<UUID> onCall;

    WhistleList(
        Minecraft minecraft,
        int width,
        int height,
        int x,
        int y,
        List<MountList.Mount> mounts,
        Consumer<UUID> onCall
    ) {
        super(
            minecraft,
            width,
            height,
            y,
            ROW_HEIGHT
        );

        this.onCall = onCall;

        setX(x);

        mounts.forEach(mount -> addEntry(new Row(mount)));
    }

    @Override
    public int getRowWidth() {
        return width - SCROLLBAR_GAP;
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

        private final MountList.Mount mount;

        private final Component name;

        private final Component kind;

        private final Component status;

        private Row(MountList.Mount mount) {
            this.mount = mount;
            this.name = Component.literal(mount.name());

            this.kind = mount.type()
                .flatMap(BuiltInRegistries.ENTITY_TYPE::getOptional)
                .map(type -> type.getDescription())
                .orElse(CommonComponents.EMPTY);

            this.status = switch (mount.state()) {
                case READY -> WhistleScreen.text("state.ready", mount.distance());
                case HERE -> WhistleScreen.text("state.here");
                case RIDDEN -> WhistleScreen.text("state.ridden");
                case AWAY -> WhistleScreen.text("state.away");
            };
        }

        @Override
        public Component getNarration() {
            return CommonComponents.joinForNarration(
                name,
                kind,
                status
            );
        }

        @Override
        public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
            return call();
        }

        @Override
        public boolean keyPressed(KeyEvent event) {
            return event.isSelection() && call();
        }

        @Override
        public void extractContent(
            GuiGraphicsExtractor graphics,
            int mouseX,
            int mouseY,
            boolean hovered,
            float partialTick
        ) {
            int left = getContentX() + 2;
            int top = getContentYMiddle() - minecraft.font.lineHeight - 1;
            int bottom = getContentYMiddle() + 1;

            graphics.text(
                minecraft.font,
                name,
                left,
                top,
                canCall() ? NAME_COLOR : DISABLED_COLOR,
                true
            );

            graphics.text(
                minecraft.font,
                kind,
                left,
                bottom,
                canCall() ? FAINT_COLOR : DISABLED_COLOR,
                true
            );

            graphics.text(
                minecraft.font,
                status,
                getContentRight() - 2 - minecraft.font.width(status),
                bottom,
                canCall() ? FAINT_COLOR : DISABLED_COLOR,
                true
            );
        }

        private boolean canCall() {
            return mount.state() == MountList.State.READY;
        }

        private boolean call() {
            if (!canCall()) {
                return false;
            }

            onCall.accept(mount.id());

            return true;
        }
    }
}
