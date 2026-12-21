package info.mudbourn.mmsgameplay.client.bestiary;

import net.minecraft.resources.Identifier;

public enum Dock {
    TOP_RIGHT(
        "trashslot/slot_attach_top_right",
        32,
        25,
        8,
        6
    ),
    LEFT_TOP(
        "trashslot/slot_attach_left_top",
        25,
        31,
        6,
        7
    );

    final Identifier sprite;
    final int width;
    final int height;
    final int slotX;
    final int slotY;

    Dock(String sprite, int width, int height, int slotX, int slotY) {
        this.sprite = Identifier.withDefaultNamespace(sprite);
        this.width = width;
        this.height = height;
        this.slotX = slotX;
        this.slotY = slotY;
    }
}
