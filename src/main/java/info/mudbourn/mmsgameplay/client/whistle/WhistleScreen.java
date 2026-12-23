package info.mudbourn.mmsgameplay.client.whistle;

import info.mudbourn.mmsgameplay.whistle.MountCall;
import info.mudbourn.mmsgameplay.whistle.MountList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public final class WhistleScreen extends Screen {

    private static final int MAX_WIDTH = 260;

    private static final int MARGIN = 8;

    private static final int LIST_TOP = 28;

    private static final int FOOTER_HEIGHT = 34;

    private static final int BUTTON_WIDTH = 100;

    private static final int BUTTON_HEIGHT = 20;

    private static final int GAP = 4;

    private static final int TITLE_COLOR = 0xFFFFFFFF;

    private final List<MountList.Mount> mounts;

    WhistleScreen(List<MountList.Mount> mounts) {
        super(text("menu"));

        this.mounts = mounts;
    }

    static Component text(String key, Object... values) {
        return Component.translatable(
            "item.mms_gameplay.mount_whistle." + key,
            values
        );
    }

    @Override
    protected void init() {
        int listWidth = Math.min(
            width - MARGIN * 2,
            MAX_WIDTH
        );

        addRenderableWidget(new WhistleList(
            minecraft,
            listWidth,
            height - LIST_TOP - FOOTER_HEIGHT,
            (width - listWidth) / 2,
            LIST_TOP,
            mounts,
            mount -> call(Optional.of(mount))
        ));

        int top = height - FOOTER_HEIGHT + (FOOTER_HEIGHT - BUTTON_HEIGHT) / 2;

        addRenderableWidget(Button
            .builder(
                text("all"),
                button -> call(Optional.empty())
            )
            .bounds(
                width / 2 - BUTTON_WIDTH - GAP / 2,
                top,
                BUTTON_WIDTH,
                BUTTON_HEIGHT
            )
            .build());

        addRenderableWidget(Button
            .builder(
                CommonComponents.GUI_CANCEL,
                button -> onClose()
            )
            .bounds(
                width / 2 + GAP / 2,
                top,
                BUTTON_WIDTH,
                BUTTON_HEIGHT
            )
            .build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);

        graphics.centeredText(
            font,
            title,
            width / 2,
            (LIST_TOP - font.lineHeight) / 2,
            TITLE_COLOR
        );
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private void call(Optional<UUID> mount) {
        ClientPlayNetworking.send(new MountCall(mount));

        onClose();
    }
}
