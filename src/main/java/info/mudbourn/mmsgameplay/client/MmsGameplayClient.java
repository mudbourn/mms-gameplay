package info.mudbourn.mmsgameplay.client;

import info.mudbourn.mmsgameplay.client.bestiary.BestiaryDock;
import info.mudbourn.mmsgameplay.client.bestiary.ClientBestiary;
import info.mudbourn.mmsgameplay.client.caption.CaptionPack;
import info.mudbourn.mmsgameplay.client.caption.CaptionRemap;
import info.mudbourn.mmsgameplay.client.combatclass.ClassClient;
import info.mudbourn.mmsgameplay.client.glider.GliderClient;
import info.mudbourn.mmsgameplay.client.storage.ElephantScreen;
import info.mudbourn.mmsgameplay.client.whistle.WhistleClient;
import info.mudbourn.mmsgameplay.storage.ElephantMenu;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.gui.screens.MenuScreens;

public class MmsGameplayClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        WaterDebug.register();

        GliderClient.register();

        CaptionPack.register();

        CaptionRemap.register();

        ClientBestiary.register();

        BestiaryDock.register();

        WhistleClient.register();

        ClassClient.register();

        MenuScreens.register(
            ElephantMenu.TYPE,
            ElephantScreen::new
        );
    }
}
