package info.mudbourn.mmsgameplay.client.caption;

import info.mudbourn.mmsgameplay.MmsGameplay;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.pack.PackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;

public final class CaptionPack {

    private CaptionPack() {}

    public static void register() {
        ResourceLoader.registerBuiltinPack(
            MmsGameplay.id("captions"),
            FabricLoader.getInstance().getModContainer(MmsGameplay.MOD_ID).orElseThrow(),
            Component.literal("MMS Captions"),
            PackActivationType.ALWAYS_ENABLED
        );
    }
}
