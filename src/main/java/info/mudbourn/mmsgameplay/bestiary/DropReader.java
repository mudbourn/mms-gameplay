package info.mudbourn.mmsgameplay.bestiary;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ReloadableServerRegistries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.storage.loot.LootTable;

final class DropReader {

    private static final int MAX_DEPTH = 6;

    private final ReloadableServerRegistries.Holder tables;
    private final DynamicOps<JsonElement> ops;

    DropReader(MinecraftServer server) {
        this.tables = server.reloadableRegistries();
        this.ops = tables.lookup().createSerializationContext(JsonOps.INSTANCE);
    }

    List<Drop> read(ResourceKey<LootTable> key) {
        return merged(
            table(
                tables.getLootTable(key),
                0
            )
        );
    }

    private List<Drop> table(LootTable table, int depth) {
        if (table == LootTable.EMPTY || depth > MAX_DEPTH) return List.of();

        JsonElement json = LootTable.DIRECT_CODEC
            .encodeStart(
                ops,
                table
            )
            .resultOrPartial()
            .orElse(null);

        return json instanceof JsonObject object
            ? table(
                object,
                depth
            )
            : List.of();
    }

    private List<Drop> table(JsonObject table, int depth) {
        List<Drop> drops = new ArrayList<>();

        for (JsonObject pool : objects(table.get("pools"))) {
            List<JsonObject> entries = objects(pool.get("entries"));
            DropCount rolls = DropCount.read(pool.get("rolls"));
            int limits = limits(pool) | (entries.size() > 1 ? Drop.CHANCE : 0);

            for (JsonObject entry : entries) {
                for (Drop drop : entry(
                    entry,
                    depth
                )) drops.add(
                    drop.scaled(
                        rolls,
                        limits
                    )
                );
            }
        }

        return drops;
    }

    private List<Drop> entry(JsonObject entry, int depth) {
        int limits = limits(entry);

        return found(
            entry,
            depth
        )
            .stream()
            .map(drop -> drop.scaled(
                count(entry),
                limits
            ))
            .toList();
    }

    private List<Drop> found(JsonObject entry, int depth) {
        return switch (path(entry)) {
            case "item" -> one(
                BuiltInRegistries.ITEM
                    .get(Identifier.parse(entry.get("name").getAsString()))
                    .stream()
                    .map(item -> (Holder<Item>) item)
            );
            case "tag" -> tagged(entry);
            case "loot_table" -> nested(
                entry.get("value"),
                depth + 1
            );
            case "alternatives" -> alternatives(
                entry,
                depth
            );
            default -> children(
                entry,
                depth
            );
        };
    }

    private List<Drop> nested(JsonElement value, int depth) {
        if (value instanceof JsonObject inline) return table(
            inline,
            depth
        );
        if (value == null || !value.isJsonPrimitive()) return List.of();

        return table(
            tables.getLootTable(
                ResourceKey.create(
                    Registries.LOOT_TABLE,
                    Identifier.parse(value.getAsString())
                )
            ),
            depth
        );
    }

    private List<Drop> children(JsonObject entry, int depth) {
        return objects(entry.get("children"))
            .stream()
            .flatMap(child -> entry(
                child,
                depth
            ).stream())
            .toList();
    }

    private List<Drop> alternatives(JsonObject entry, int depth) {
        List<Drop> drops = children(
            entry,
            depth
        );

        if (drops.size() < 2) return drops;

        Drop first = drops.getFirst();

        if (!drops.stream().skip(1).allMatch(drop -> (drop.limits() & ~Drop.SPECIAL) == (first.limits() & ~Drop.SPECIAL)
            && drop.min() == first.min()
            && drop.max() == first.max())) return drops;

        return List.of(new Drop(
            drops.stream().flatMap(drop -> drop.choices().stream()).distinct().toList(),
            first.min(),
            first.max(),
            first.limits() & ~Drop.SPECIAL
        ));
    }

    private static List<Drop> tagged(JsonObject entry) {
        TagKey<Item> tag = TagKey.create(
            Registries.ITEM,
            Identifier.parse(entry.get("items").getAsString().replace("#", ""))
        );

        return one(
            BuiltInRegistries.ITEM
                .get(tag)
                .stream()
                .flatMap(items -> items.stream())
        );
    }

    private static List<Drop> one(Stream<Holder<Item>> choices) {
        List<Holder<Item>> items = choices.toList();

        return items.isEmpty()
            ? List.of()
            : List.of(new Drop(
                items,
                1,
                1,
                0
            ));
    }

    private static DropCount count(JsonObject entry) {
        for (JsonObject modifier : objects(entry.get("modifier"))) {
            if (path(modifier).equals("set_count")) return DropCount.read(modifier.get("count"));
        }

        return DropCount.ONE;
    }

    private static int limits(JsonObject owner) {
        int limits = 0;

        for (JsonObject condition : objects(owner.get("condition"))) limits |= limit(condition);

        return limits;
    }

    private static int limit(JsonObject condition) {
        return switch (path(condition)) {
            case "killed_by_player" -> Drop.PLAYER_KILL;
            case "random_chance", "random_chance_with_enchanted_bonus" -> Drop.CHANCE;
            case "all_of" -> objects(condition.get("terms"))
                .stream()
                .mapToInt(DropReader::limit)
                .reduce(
                    0,
                    (left, right) -> left | right
                );
            default -> Drop.SPECIAL;
        };
    }

    private static List<Drop> merged(List<Drop> drops) {
        Map<Set<Holder<Item>>, Drop> merged = new LinkedHashMap<>();

        for (Drop drop : drops) merged.merge(
            Set.copyOf(drop.choices()),
            drop,
            (left, right) -> new Drop(
                left.choices(),
                Math.min(
                    left.min(),
                    right.min()
                ),
                Math.max(
                    left.max(),
                    right.max()
                ),
                left.limits() & right.limits()
            )
        );

        return List.copyOf(merged.values());
    }

    private static String path(JsonObject object) {
        return object.has("type")
            ? Identifier.parse(object.get("type").getAsString()).getPath()
            : "";
    }

    private static List<JsonObject> objects(JsonElement json) {
        if (json instanceof JsonObject object) return List.of(object);
        if (!(json instanceof JsonArray array)) return List.of();

        return array
            .asList()
            .stream()
            .filter(JsonElement::isJsonObject)
            .map(JsonElement::getAsJsonObject)
            .toList();
    }
}
