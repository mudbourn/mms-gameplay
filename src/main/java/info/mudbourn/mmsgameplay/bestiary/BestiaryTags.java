package info.mudbourn.mmsgameplay.bestiary;

import info.mudbourn.mmsgameplay.MmsGameplay;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.biome.Biome;

final class BestiaryTags {

    static final TagKey<EntityType<?>> HIDDEN = of("hidden");
    static final TagKey<EntityType<?>> HOSTILE = of("hostile");
    static final TagKey<EntityType<?>> MONSTERS = of("monsters");
    static final TagKey<EntityType<?>> NEUTRAL = of("neutral");
    static final TagKey<EntityType<?>> PASSIVE = of("passive");

    static final TagKey<Biome> NOT_IN_OVERWORLD = TagKey.create(
        Registries.BIOME,
        MmsGameplay.id("bestiary/not_in_overworld")
    );

    private BestiaryTags() {}

    private static TagKey<EntityType<?>> of(String path) {
        return TagKey.create(
            Registries.ENTITY_TYPE,
            MmsGameplay.id("bestiary/" + path)
        );
    }
}
