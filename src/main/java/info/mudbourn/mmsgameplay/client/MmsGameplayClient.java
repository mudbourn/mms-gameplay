package info.mudbourn.mmsgameplay.client;

import info.mudbourn.mmsgameplay.client.bestiary.BestiaryDock;
import info.mudbourn.mmsgameplay.client.bestiary.ClientBestiary;
import info.mudbourn.mmsgameplay.client.caption.CaptionPack;
import info.mudbourn.mmsgameplay.client.caption.CaptionRemap;
import info.mudbourn.mmsgameplay.client.glider.GliderClient;
import net.fabricmc.api.ClientModInitializer;

public class MmsGameplayClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        WaterDebug.register();
        GliderClient.register();

        CaptionPack.register();

        CaptionRemap.register();

        ClientBestiary.register();

        BestiaryDock.register();
    }
}
