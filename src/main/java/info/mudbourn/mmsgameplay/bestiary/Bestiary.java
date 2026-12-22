package info.mudbourn.mmsgameplay.bestiary;

import info.mudbourn.mmsgameplay.advancement.BestiaryMilestones;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.ServerStatsCounter;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.EntityType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Bestiary {

    static final Logger LOGGER = LoggerFactory.getLogger(Bestiary.class);

    private static final int LOOK_INTERVAL = 10;
    private static BestiaryIndex index = BestiaryIndex.EMPTY;

    private Bestiary() {}

    public static void register() {
        Sightings.register();

        PayloadTypeRegistry.serverboundPlay().register(
            BestiaryRequest.TYPE,
            BestiaryRequest.CODEC
        );

        PayloadTypeRegistry.clientboundPlay().register(
            BestiaryContents.TYPE,
            BestiaryContents.CODEC
        );

        PayloadTypeRegistry.clientboundPlay().register(
            BestiaryProgress.TYPE,
            BestiaryProgress.CODEC
        );

        ServerPlayNetworking.registerGlobalReceiver(
            BestiaryRequest.TYPE,
            (request, context) -> answer(
                context.player(),
                request
            )
        );

        ServerLifecycleEvents.SERVER_STARTED.register(Bestiary::rebuild);

        ServerLifecycleEvents.SERVER_STOPPED.register(server -> index = BestiaryIndex.EMPTY);

        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, resources, success) -> {
            if (success) rebuild(server);
        });

        ServerTickEvents.END_SERVER_TICK.register(Bestiary::look);
    }

    public static boolean isMonster(EntityType<?> type) {
        return index.isMonster(type);
    }

    public static int monsterKinds(ServerPlayer player) {
        ServerStatsCounter stats = player.getStats();

        return (int) index.entries()
            .stream()
            .map(MobEntry::type)
            .filter(index::isMonster)
            .filter(type -> stats.getValue(Stats.ENTITY_KILLED.get(type)) > 0)
            .count();
    }

    public static int discoveries(ServerPlayer player) {
        return (int) index.entries()
            .stream()
            .filter(entry -> discovered(
                player,
                entry.type()
            ))
            .count();
    }

    private static void rebuild(MinecraftServer server) {
        index = BestiaryIndex.build(
            server,
            index.revision() + 1
        );
    }

    private static void look(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if ((server.getTickCount() + player.getId()) % LOOK_INTERVAL != 0 || player.isSpectator()) continue;

            if (Sightings.look(
                player,
                index
            )) BestiaryMilestones.check(player);
        }
    }

    private static void answer(ServerPlayer player, BestiaryRequest request) {
        if (request.revision() != index.revision()) ServerPlayNetworking.send(
            player,
            new BestiaryContents(
                index.revision(),
                index.entries()
            )
        );

        ServerPlayNetworking.send(
            player,
            new BestiaryProgress(kills(player))
        );
    }

    private static Map<EntityType<?>, Integer> kills(ServerPlayer player) {
        Map<EntityType<?>, Integer> kills = new HashMap<>();

        for (MobEntry entry : index.entries()) {
            EntityType<?> type = entry.type();

            if (discovered(
                player,
                type
            )) kills.put(
                type,
                player.getStats().getValue(Stats.ENTITY_KILLED.get(type))
            );
        }

        return kills;
    }

    private static boolean discovered(ServerPlayer player, EntityType<?> type) {
        ServerStatsCounter stats = player.getStats();

        return stats.getValue(Stats.ENTITY_KILLED.get(type)) > 0
            || stats.getValue(Stats.ENTITY_KILLED_BY.get(type)) > 0
            || Sightings.has(
                player,
                type
            );
    }
}
