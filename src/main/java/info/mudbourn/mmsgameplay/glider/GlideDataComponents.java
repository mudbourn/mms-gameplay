package info.mudbourn.mmsgameplay.glider;

import info.mudbourn.mmsgameplay.MmsGameplay;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;

public final class GlideDataComponents {

    public static final DataComponentType<ParticleOptions> PARTICLE_EFFECT = Registry.register(
        BuiltInRegistries.DATA_COMPONENT_TYPE,
        MmsGameplay.id("particle_effect"),
        DataComponentType.<ParticleOptions>builder()
            .persistent(ParticleTypes.CODEC)
            .build()
    );

    private GlideDataComponents() {}

    public static void register() {}
}
