package info.mudbourn.mmsgameplay.bestiary;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;

final class BestiaryIndex {

    static final BestiaryIndex EMPTY = new BestiaryIndex(
        0,
        Map.of()
    );

    private static final float UNSET_HEALTH = 1024.0F;

    private final int revision;
    private final Map<EntityType<?>, MobEntry> entries;

    private BestiaryIndex(int revision, Map<EntityType<?>, MobEntry> entries) {
        this.revision = revision;
        this.entries = entries;
    }

    static BestiaryIndex build(MinecraftServer server, int revision) {
        long started = System.nanoTime();
        ServerLevel level = server.overworld();
        SpawnMap spawns = new SpawnMap(server);
        DropReader drops = new DropReader(server);
        Map<EntityType<?>, MobEntry> entries = new LinkedHashMap<>();

        for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
            if (type.builtInRegistryHolder().is(BestiaryTags.HIDDEN) || !type.requiredFeatures().isSubsetOf(level.enabledFeatures())) continue;

            sample(
                level,
                type
            ).ifPresent(mob -> entries.put(
                type,
                entry(
                    mob,
                    spawns,
                    drops
                )
            ));
        }

        Bestiary.LOGGER.info(
            "Bestiary lists {} mobs, read in {} ms",
            entries.size(),
            (System.nanoTime() - started) / 1_000_000
        );

        return new BestiaryIndex(
            revision,
            entries
        );
    }

    int revision() {
        return revision;
    }

    boolean lists(EntityType<?> type) {
        return entries.containsKey(type);
    }

    boolean isMonster(EntityType<?> type) {
        MobEntry entry = entries.get(type);

        return entry != null
            && (entry.disposition() == Disposition.HOSTILE || type.builtInRegistryHolder().is(BestiaryTags.MONSTERS));
    }

    List<MobEntry> entries() {
        return List.copyOf(entries.values());
    }

    private static MobEntry entry(Mob mob, SpawnMap spawns, DropReader drops) {
        EntityType<?> type = mob.getType();

        return new MobEntry(
            type,
            Disposition.of(mob),
            base(
                mob,
                Attributes.MAX_HEALTH
            ),
            base(
                mob,
                Attributes.ATTACK_DAMAGE
            ),
            base(
                mob,
                Attributes.ARMOR
            ),
            spawns.habitats(type),
            spawns.structures(type),
            type
                .getDefaultLootTable()
                .map(drops::read)
                .orElse(List.of())
        );
    }

    private static Optional<Mob> sample(ServerLevel level, EntityType<?> type) {
        try {
            if (!(type.create(
                level,
                EntitySpawnReason.LOAD
            ) instanceof Mob mob)) return Optional.empty();

            settle(
                level,
                mob
            );

            return Optional.of(mob);
        } catch (RuntimeException error) {
            Bestiary.LOGGER.warn(
                "Bestiary skipped {}",
                EntityType.getKey(type),
                error
            );

            return Optional.empty();
        }
    }

    private static void settle(ServerLevel level, Mob mob) {
        if (mob.getMaxHealth() < UNSET_HEALTH) return;

        mob.finalizeSpawn(
            level,
            new DifficultyInstance(
                level.getDifficulty(),
                0L,
                0L,
                0.0F
            ),
            EntitySpawnReason.LOAD,
            null
        );
    }

    private static float base(Mob mob, Holder<Attribute> attribute) {
        return mob.getAttributes().hasAttribute(attribute)
            ? (float) mob.getAttributeBaseValue(attribute)
            : 0.0F;
    }
}
