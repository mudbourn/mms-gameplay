package info.mudbourn.mmsgameplay.advancement;

import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

import java.util.Locale;

public enum ToolAdvancements {
    GLIDE_1KM,
    GLIDER_BOOST,
    FULL_BUNDLE;

    private final Identifier id = Identifier.fromNamespaceAndPath(
        "mms_gameplay",
        "tools/" + name().toLowerCase(Locale.ROOT)
    );

    public void grant(ServerPlayer player) {
        AdvancementGrants.finish(
            player,
            this.id
        );
    }
}
