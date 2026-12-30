package info.mudbourn.mmsgameplay.client.combatclass;

import net.minecraft.network.chat.Component;

final class ClassText {

    private ClassText() {}

    static Component of(String key) {
        return Component.translatable("combat_class.mms_gameplay." + key);
    }

    static Component menu(String key) {
        return Component.translatable("gui.mms_gameplay.combat_class." + key);
    }
}
