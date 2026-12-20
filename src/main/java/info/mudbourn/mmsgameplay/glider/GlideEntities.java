package info.mudbourn.mmsgameplay.glider;

import info.mudbourn.mmsgameplay.MmsGameplay;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public final class GlideEntities {

    public static final EntityType<GliderEntity> GLIDER = registerType();

    private GlideEntities() {}

    public static void register() {}

    private static EntityType<GliderEntity> registerType() {
        Identifier id = MmsGameplay.id("hang_glider");

        return Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            id,
            EntityType.Builder.of(
                    GliderEntity::new,
                    MobCategory.MISC
                )
                .clientTrackingRange(5)
                .updateInterval(1)
                .sized(
                    0.8F,
                    1.3F
                )
                .build(ResourceKey.create(Registries.ENTITY_TYPE, id))
        );
    }
}
