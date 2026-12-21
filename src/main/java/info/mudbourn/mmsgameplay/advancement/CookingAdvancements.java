package info.mudbourn.mmsgameplay.advancement;

import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

import java.util.Locale;

public enum CookingAdvancements {
    CRAFTED,
    COOKED,
    SMOKED,
    TEN_DISHES;

    private final Identifier id = Identifier.fromNamespaceAndPath(
        "mms_gameplay",
        "cooking/" + name().toLowerCase(Locale.ROOT)
    );

    public void grant(ServerPlayer player) {
        AdvancementGrants.finish(
            player,
            this.id
        );
    }
}
