package info.mudbourn.mmsgameplay.client;

import net.fabricmc.api.ClientModInitializer;

public class MmsGameplayClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        WaterDebug.register();
    }
}
