package info.mudbourn.mmsgameplay.glider;

import info.mudbourn.mmsgameplay.MmsGameplay;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;

public final class GlideDimensionTags {

    public static final TagKey<DimensionType> VOID_PICKUP = of("pick_hang_glider_in_void");

    public static final TagKey<DimensionType> LOW_GRAVITY = of("low_gravity");

    public static final TagKey<DimensionType> HIGH_GRAVITY = of("high_gravity");

    private GlideDimensionTags() {}

    public static boolean isIn(Level level, TagKey<DimensionType> tag) {
        return level
            .registryAccess()
            .lookupOrThrow(Registries.DIMENSION_TYPE)
            .wrapAsHolder(level.dimensionType())
            .is(tag);
    }

    private static TagKey<DimensionType> of(String path) {
        return TagKey.create(
            Registries.DIMENSION_TYPE,
            MmsGameplay.id(path)
        );
    }
}
