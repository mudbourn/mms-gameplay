package info.mudbourn.mmsgameplay.client.combatclass;

import info.mudbourn.mmsgameplay.combatclass.ClassMenu;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;

public final class ClassClient {

    private static ClassMenu waiting;

    private ClassClient() {}

    public static void register() {
        ClassTooltip.register();

        ClientPlayNetworking.registerGlobalReceiver(
            ClassMenu.TYPE,
            (menu, context) -> waiting = menu
        );

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> waiting = null);

        ClientTickEvents.END_CLIENT_TICK.register(ClassClient::open);
    }

    static void settled() {
        waiting = null;
    }

    private static void open(Minecraft minecraft) {
        if (waiting == null || minecraft.player == null || minecraft.gui.screen() != null) return;

        ClassMenu menu = waiting;

        if (menu.picked().isPresent()) settled();

        minecraft.gui.setScreen(ClassScreen.open(menu));
    }
}
