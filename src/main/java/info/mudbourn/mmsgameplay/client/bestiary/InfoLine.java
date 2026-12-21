package info.mudbourn.mmsgameplay.client.bestiary;

import info.mudbourn.mmsgameplay.bestiary.Drop;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Util;
import net.minecraft.world.item.ItemStack;

sealed interface InfoLine {

    int height();

    void extract(GuiGraphicsExtractor graphics, Font font, int x, int y);

    record Text(
        FormattedCharSequence text,
        int color
    ) implements InfoLine {

        @Override
        public int height() {
            return 10;
        }

        @Override
        public void extract(GuiGraphicsExtractor graphics, Font font, int x, int y) {
            graphics.text(
                font,
                text,
                x,
                y,
                color,
                false
            );
        }
    }

    record Gap(int height) implements InfoLine {

        @Override
        public void extract(GuiGraphicsExtractor graphics, Font font, int x, int y) {}
    }

    record Item(Drop drop) implements InfoLine {

        static final int SIZE = 16;
        private static final long CYCLE_MILLIS = 1000L;

        @Override
        public int height() {
            return 0;
        }

        @Override
        public void extract(GuiGraphicsExtractor graphics, Font font, int x, int y) {
            int shown = (int) (Util.getMillis() / CYCLE_MILLIS % drop.choices().size());

            graphics.item(
                new ItemStack(drop.choices().get(shown)),
                x,
                y
            );
        }
    }

    record Indented(
        InfoLine line,
        int indent
    ) implements InfoLine {

        @Override
        public int height() {
            return line.height();
        }

        @Override
        public void extract(GuiGraphicsExtractor graphics, Font font, int x, int y) {
            line.extract(
                graphics,
                font,
                x + indent,
                y
            );
        }
    }
}
