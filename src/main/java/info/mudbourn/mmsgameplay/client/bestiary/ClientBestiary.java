package info.mudbourn.mmsgameplay.client.bestiary;

import info.mudbourn.mmsgameplay.bestiary.BestiaryContents;
import info.mudbourn.mmsgameplay.bestiary.BestiaryProgress;
import info.mudbourn.mmsgameplay.bestiary.BestiaryRequest;
import info.mudbourn.mmsgameplay.bestiary.Disposition;
import info.mudbourn.mmsgameplay.bestiary.MobEntry;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.EntityType;

public final class ClientBestiary {

    private static int revision;
    private static List<MobEntry> entries = List.of();
    private static Map<EntityType<?>, Integer> kills = Map.of();

    private ClientBestiary() {}

    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(
            BestiaryContents.TYPE,
            (contents, context) -> {
                revision = contents.revision();
                entries = contents.entries();
            }
        );

        ClientPlayNetworking.registerGlobalReceiver(
            BestiaryProgress.TYPE,
            (progress, context) -> {
                kills = progress.kills();

                refresh(context.client());
            }
        );

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(ClientBestiary::clear));
    }

    static void request() {
        if (ClientPlayNetworking.canSend(BestiaryRequest.TYPE)) ClientPlayNetworking.send(new BestiaryRequest(revision));
    }

    static List<MobEntry> entries() {
        return entries;
    }

    static int kills(MobEntry entry) {
        return kills.getOrDefault(
            entry.type(),
            0
        );
    }

    static boolean unrestricted() {
        return Minecraft.getInstance().player.isCreative();
    }

    static boolean discovered(MobEntry entry) {
        return kills.containsKey(entry.type());
    }

    static Stage stage(MobEntry entry) {
        if (unrestricted()) return Stage.KNOWN;
        if (!discovered(entry)) return Stage.UNKNOWN;

        return kills(entry) > 0 || entry.disposition() == Disposition.PASSIVE
            ? Stage.KNOWN
            : Stage.SEEN;
    }

    private static void refresh(Minecraft client) {
        if (client.gui.screen() instanceof BestiaryScreen screen) screen.refresh();
    }

    private static void clear() {
        revision = 0;
        entries = List.of();
        kills = Map.of();
    }
}
