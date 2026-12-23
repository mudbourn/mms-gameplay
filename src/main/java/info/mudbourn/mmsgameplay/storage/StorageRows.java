package info.mudbourn.mmsgameplay.storage;

import java.util.function.Consumer;
import java.util.function.IntUnaryOperator;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;

public final class StorageRows {

    public static final int WIDTH = 9;

    public static final int SLOT_SIZE = 18;

    private static final int LEFT = 8;

    private static final int TOP = 74;

    private static final int GAP = 4;

    private StorageRows() {}

    public static int extraHeight(int slots) {
        return slots == 0 ? 0 : rows(slots) * SLOT_SIZE + GAP;
    }

    public static int x(int slot, int slots) {
        int inRow = Math.min(WIDTH, slots - slot / WIDTH * WIDTH);

        return LEFT + (WIDTH - inRow) * SLOT_SIZE / 2 + slot % WIDTH * SLOT_SIZE;
    }

    public static int y(int slot) {
        return TOP + slot / WIDTH * SLOT_SIZE;
    }

    public static void add(Container container, int slots, IntUnaryOperator index, Consumer<Slot> menu) {
        for (int slot = 0; slot < slots; slot++) {
            menu.accept(new Slot(
                container,
                index.applyAsInt(slot),
                x(slot, slots),
                y(slot)
            ));
        }
    }

    private static int rows(int slots) {
        return (slots + WIDTH - 1) / WIDTH;
    }
}
