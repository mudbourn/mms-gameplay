package info.mudbourn.mmsgameplay.client.caption;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import info.mudbourn.mmsgameplay.MmsGameplay;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.reloader.SimpleReloadListener;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class CaptionRemap {

    // Constants //
        private static final Logger LOGGER = LoggerFactory.getLogger(CaptionRemap.class);

        private static final Identifier TABLE = MmsGameplay.id("caption_remap.json");

        private static final double RANGE = 0.6;
    // END Constants //

    // State //
        private static volatile Map<Identifier, Map<EntityType<?>, String>> bySound = Map.of();
    // END State //

    private CaptionRemap() {}

    public static void register() {
        ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(
            MmsGameplay.id("caption_remap"),
            new Loader()
        );
    }

    public static Component remap(Component original, SoundInstance sound) {
        Map<EntityType<?>, String> rows = bySound.get(sound.getIdentifier());

        if (rows == null) {
            return original;
        }

        ClientLevel level = Minecraft.getInstance().level;

        if (level == null) {
            return original;
        }

        Vec3 at = new Vec3(
            sound.getX(),
            sound.getY(),
            sound.getZ()
        );

        List<Entity> near = level.getEntities(
            (Entity) null,
            AABB.ofSize(
                at,
                RANGE * 2,
                RANGE * 2,
                RANGE * 2
            ).inflate(RANGE),
            entity -> rows.containsKey(entity.getType()) && entity.getBoundingBox().inflate(RANGE).contains(at)
        );

        Entity best = null;

        for (Entity entity : near) {
            if (best == null || entity.position().distanceToSqr(at) < best.position().distanceToSqr(at)) {
                best = entity;
            }
        }

        if (best == null) {
            return original;
        }

        return Component.translatable(rows.get(best.getType()));
    }

    private record Row(Identifier entity, Map<Identifier, String> sounds) {}

    private static final class Loader extends SimpleReloadListener<List<Row>> {

        @Override
        protected List<Row> prepare(PreparableReloadListener.SharedState state) {
            List<Row> rows = new ArrayList<>();

            for (Resource resource : state.resourceManager().getResourceStack(TABLE)) {
                try (BufferedReader reader = resource.openAsReader()) {
                    JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();

                    for (JsonElement element : root.getAsJsonArray("rows")) {
                        JsonObject row = element.getAsJsonObject();

                        Identifier entity = Identifier.tryParse(row.get("entity").getAsString());

                        if (entity == null) {
                            continue;
                        }

                        Map<Identifier, String> sounds = new HashMap<>();

                        for (Map.Entry<String, JsonElement> sound : row.getAsJsonObject("sounds").entrySet()) {
                            Identifier id = Identifier.tryParse(sound.getKey());

                            if (id != null) {
                                sounds.put(
                                    id,
                                    sound.getValue().getAsString()
                                );
                            }
                        }

                        rows.add(new Row(
                            entity,
                            sounds
                        ));
                    }
                } catch (IOException | RuntimeException exception) {
                    LOGGER.warn(
                        "Skipping caption remap table from {}",
                        resource.sourcePackId(),
                        exception
                    );
                }
            }

            return rows;
        }

        @Override
        protected void apply(List<Row> rows, PreparableReloadListener.SharedState state) {
            Map<Identifier, Map<EntityType<?>, String>> table = new HashMap<>();

            for (Row row : rows) {
                BuiltInRegistries.ENTITY_TYPE.getOptional(row.entity()).ifPresent(type -> {
                    for (Map.Entry<Identifier, String> sound : row.sounds().entrySet()) {
                        table.computeIfAbsent(
                            sound.getKey(),
                            key -> new HashMap<>()
                        ).put(
                            type,
                            sound.getValue()
                        );
                    }
                });
            }

            bySound = table;
        }
    }
}
