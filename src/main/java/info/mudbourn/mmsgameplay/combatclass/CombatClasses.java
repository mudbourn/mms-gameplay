package info.mudbourn.mmsgameplay.combatclass;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import info.mudbourn.mmsgameplay.MmsGameplay;
import java.io.Reader;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class CombatClasses {

    private static final Logger LOGGER = LoggerFactory.getLogger(CombatClasses.class);
    private static final String FOLDER = "combat_class";
    private static final String EXTENSION = ".json";
    private static final int INTERVAL = 10;
    private static final boolean ORIGINS = FabricLoader.getInstance().isModLoaded("origins");

    private static final AttachmentType<ClassPick> PICK = AttachmentRegistry.create(
        MmsGameplay.id("combat_class"),
        builder -> builder
            .persistent(ClassPick.CODEC)
            .copyOnDeath()
    );

    private static final Set<UUID> offered = new HashSet<>();
    private static Map<String, CombatClass> classes = Map.of();

    private CombatClasses() {}

    public static void register() {
        PayloadTypeRegistry.clientboundPlay().register(
            ClassMenu.TYPE,
            ClassMenu.CODEC
        );

        PayloadTypeRegistry.serverboundPlay().register(
            ClassPick.TYPE,
            ClassPick.STREAM_CODEC
        );

        ServerPlayNetworking.registerGlobalReceiver(
            ClassPick.TYPE,
            (pick, context) -> {
                if (!choose(
                    context.player(),
                    pick
                )) offered.remove(context.player().getUUID());
            }
        );

        ServerLifecycleEvents.SERVER_STARTED.register(CombatClasses::load);

        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, resources, success) -> {
            if (success) load(server);
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> offered.remove(handler.player.getUUID()));

        ServerTickEvents.END_SERVER_TICK.register(CombatClasses::tick);

        ClassCommand.register();
    }

    static Map<String, CombatClass> all() {
        return classes;
    }

    static Optional<ClassPick> picked(ServerPlayer player) {
        return Optional.ofNullable(player.getAttached(PICK));
    }

    static void show(ServerPlayer player) {
        ServerPlayNetworking.send(
            player,
            new ClassMenu(
                classes.entrySet()
                    .stream()
                    .map(entry -> entry(
                        player,
                        entry.getKey(),
                        entry.getValue()
                    ))
                    .toList(),
                picked(player)
            )
        );
    }

    static void reset(ServerPlayer player) {
        player.removeAttached(PICK);

        offered.remove(player.getUUID());
    }

    static boolean choose(ServerPlayer player, ClassPick pick) {
        if (player.hasAttached(PICK) || !ready(player)) return false;

        CombatClass chosen = classes.get(pick.combatClass());

        if (chosen == null) return false;

        Optional<CombatClass.Option> option = chosen.options()
            .stream()
            .filter(found -> found.id().equals(pick.option()))
            .findFirst()
            .flatMap(found -> pick.staff() ? found.withStaff() : Optional.of(found));

        if (option.isEmpty()) return false;

        player.setAttached(
            PICK,
            pick
        );

        StarterKit.give(
            player,
            option.get()
        );

        return true;
    }

    private static ClassMenu.Entry entry(ServerPlayer player, String id, CombatClass combatClass) {
        return new ClassMenu.Entry(
            id,
            CombatClass.stack(
                combatClass.icon(),
                1
            ),
            combatClass.options()
                .stream()
                .map(option -> new ClassMenu.Choice(
                    option.id(),
                    CombatClass.stack(
                        option.icon(),
                        1
                    ),
                    gear(
                        player,
                        option
                    ),
                    option.withStaff().map(staff -> gear(
                        player,
                        staff
                    ))
                ))
                .toList()
        );
    }

    private static ClassMenu.Gear gear(ServerPlayer player, CombatClass.Option option) {
        return new ClassMenu.Gear(
            StarterKit.preview(
                player,
                option
            ),
            option.tiers()
                .stream()
                .map(item -> CombatClass.stack(
                    item,
                    1
                ))
                .filter(stack -> !stack.isEmpty())
                .toList()
        );
    }

    private static void tick(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if ((server.getTickCount() + player.getId()) % INTERVAL != 0) continue;

            ClassBuffs.refresh(player);

            if (!player.hasAttached(PICK)) offer(player);
        }
    }

    private static void offer(ServerPlayer player) {
        if (classes.isEmpty() || !player.isAlive() || !ready(player)) return;

        if (!ServerPlayNetworking.canSend(
            player,
            ClassMenu.TYPE
        )) return;

        if (offered.add(player.getUUID())) show(player);
    }

    private static boolean ready(ServerPlayer player) {
        return !ORIGINS || OriginsPicked.by(player);
    }

    private static void load(MinecraftServer server) {
        Map<String, CombatClass> loaded = new HashMap<>();

        server.getResourceManager()
            .listResources(
                FOLDER,
                file -> file.getPath().endsWith(EXTENSION)
            )
            .forEach((file, resource) -> read(
                file,
                resource
            ).ifPresent(combatClass -> loaded.put(
                file.getPath().substring(
                    FOLDER.length() + 1,
                    file.getPath().length() - EXTENSION.length()
                ),
                combatClass
            )));

        Map<String, CombatClass> sorted = new LinkedHashMap<>();

        loaded.entrySet()
            .stream()
            .sorted(Comparator.comparingInt(entry -> entry.getValue().order()))
            .forEach(entry -> sorted.put(
                entry.getKey(),
                entry.getValue()
            ));

        classes = sorted;
    }

    private static Optional<CombatClass> read(Identifier file, Resource resource) {
        try (Reader reader = resource.openAsReader()) {
            return CombatClass.CODEC
                .parse(
                    JsonOps.INSTANCE,
                    JsonParser.parseReader(reader)
                )
                .resultOrPartial(problem -> LOGGER.error(
                    "Could not read combat class {}: {}",
                    file,
                    problem
                ))
                .map(CombatClasses::withPresentOptions)
                .filter(combatClass -> !combatClass.options().isEmpty());
        } catch (Exception exception) {
            LOGGER.error(
                "Could not read combat class {}",
                file,
                exception
            );

            return Optional.empty();
        }
    }

    private static CombatClass withPresentOptions(CombatClass combatClass) {
        List<CombatClass.Option> present = combatClass.options()
            .stream()
            .filter(CombatClass.Option::available)
            .toList();

        return new CombatClass(
            combatClass.order(),
            combatClass.icon(),
            combatClass.mainHand(),
            combatClass.offHand(),
            combatClass.buffs(),
            present
        );
    }
}
