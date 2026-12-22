package info.mudbourn.mmsgameplay.advancement;

import info.mudbourn.mmsgameplay.MmsGameplay;
import info.mudbourn.mmsgameplay.bestiary.Bestiary;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.level.ServerPlayer;

public final class BestiaryMilestones {

    private static final int[] MILESTONES = {
        10,
        50,
        100,
        200,
        300
    };

    private BestiaryMilestones() {}

    public static void register() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> check(handler.getPlayer()));

        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (entity instanceof ServerPlayer player) check(player);
        });
    }

    public static void check(ServerPlayer player) {
        int discoveries = Bestiary.discoveries(player);

        for (int milestone : MILESTONES) {
            if (discoveries >= milestone) AdvancementGrants.finish(
                player,
                MmsGameplay.id("bestiary/discover_" + milestone)
            );
        }
    }
}
