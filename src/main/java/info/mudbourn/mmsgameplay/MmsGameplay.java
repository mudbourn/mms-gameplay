package info.mudbourn.mmsgameplay;

import info.mudbourn.mmsgameplay.ghast.GhastBoost;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;

public class MmsGameplay implements ModInitializer {

    public static final String MOD_ID = "mms_gameplay";

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(
            MOD_ID,
            path
        );
    }

    @Override
    public void onInitialize() {
        GhastBoost.register();
    }
}
