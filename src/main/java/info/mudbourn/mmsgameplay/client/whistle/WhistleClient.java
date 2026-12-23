package info.mudbourn.mmsgameplay.client.whistle;

import info.mudbourn.mmsgameplay.whistle.MountList;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public final class WhistleClient {

    private WhistleClient() {}

    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(
            MountList.TYPE,
            (list, context) -> context.client().gui.setScreen(new WhistleScreen(list.mounts()))
        );
    }
}
