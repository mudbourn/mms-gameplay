package info.mudbourn.mmsgameplay.bestiary;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.levelgen.structure.Structure;

final class SpawnMap {

    private final Map<EntityType<?>, List<Habitat>> habitats = new HashMap<>();
    private final Map<EntityType<?>, Set<Identifier>> structures = new HashMap<>();

    SpawnMap(MinecraftServer server) {
        for (ServerLevel level : server.getAllLevels()) readDimension(level);

        server
            .registryAccess()
            .lookupOrThrow(Registries.STRUCTURE)
            .listElements()
            .forEach(structure -> readStructure(
                structure.key().identifier(),
                structure.value()
            ));
    }

    List<Habitat> habitats(EntityType<?> type) {
        return habitats.getOrDefault(
            type,
            List.of()
        );
    }

    List<Identifier> structures(EntityType<?> type) {
        return List.copyOf(
            structures.getOrDefault(
                type,
                Set.of()
            )
        );
    }

    private void readDimension(ServerLevel level) {
        boolean overworld = level.dimension() == Level.OVERWORLD;
        Set<Holder<Biome>> biomes = level
            .getChunkSource()
            .getGenerator()
            .getBiomeSource()
            .possibleBiomes()
            .stream()
            .filter(biome -> !overworld || !biome.is(BestiaryTags.NOT_IN_OVERWORLD))
            .collect(Collectors.toSet());
        MobSpawnSettings base = level
            .dimensionType()
            .attributes()
            .applyModifier(
                EnvironmentAttributes.NATURAL_MOB_SPAWNS,
                EnvironmentAttributes.NATURAL_MOB_SPAWNS.defaultValue()
            );
        Map<EntityType<?>, List<Holder<Biome>>> found = new HashMap<>();

        for (Holder<Biome> biome : biomes) {
            for (EntityType<?> type : spawns(
                biome,
                base
            )) found
                .computeIfAbsent(
                    type,
                    key -> new ArrayList<>()
                )
                .add(biome);
        }

        found.forEach((type, homes) -> habitats
            .computeIfAbsent(
                type,
                key -> new ArrayList<>()
            )
            .add(new Habitat(
                level.dimension().identifier(),
                biomes.size(),
                List.copyOf(homes)
            )));
    }

    private void readStructure(Identifier id, Structure structure) {
        structure
            .spawnOverrides()
            .values()
            .stream()
            .flatMap(override -> override.spawns().unwrap().stream())
            .forEach(spawn -> structures
                .computeIfAbsent(
                    spawn.value().type(),
                    key -> new TreeSet<>()
                )
                .add(id));
    }

    private static Set<EntityType<?>> spawns(Holder<Biome> biome, MobSpawnSettings base) {
        MobSpawnSettings settings = biome
            .value()
            .getAttributes()
            .applyModifier(
                EnvironmentAttributes.NATURAL_MOB_SPAWNS,
                base
            );

        return settings
            .definedCategories()
            .stream()
            .flatMap(category -> settings.getMobsToSpawn(category).unwrap().stream())
            .map(spawn -> spawn.value().type())
            .collect(Collectors.toSet());
    }
}
