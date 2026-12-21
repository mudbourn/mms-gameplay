package info.mudbourn.mmsgameplay.advancement;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.ServerPlayer;

final class AdvancementGrants {

    private AdvancementGrants() {}

    static void finish(
        ServerPlayer player,
        Identifier id
    ) {
        AdvancementHolder advancement = player.level().getServer().getAdvancements().get(id);

        if (advancement == null) return;

        PlayerAdvancements advancements = player.getAdvancements();

        for (String criterion : advancements.getOrStartProgress(advancement).getRemainingCriteria()) {
            advancements.award(
                advancement,
                criterion
            );
        }
    }

    static void award(
        ServerPlayer player,
        Identifier id,
        String criterion
    ) {
        AdvancementHolder advancement = player.level().getServer().getAdvancements().get(id);

        if (advancement == null) return;

        player.getAdvancements().award(
            advancement,
            criterion
        );
    }
}
