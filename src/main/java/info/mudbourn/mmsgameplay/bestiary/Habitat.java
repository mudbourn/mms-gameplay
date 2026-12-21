package info.mudbourn.mmsgameplay.bestiary;

import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.biome.Biome;

public record Habitat(
    Identifier dimension,
    int biomeCount,
    List<Holder<Biome>> biomes
) {

    static final StreamCodec<RegistryFriendlyByteBuf, Habitat> CODEC = StreamCodec.composite(
        Identifier.STREAM_CODEC,
        Habitat::dimension,
        ByteBufCodecs.VAR_INT,
        Habitat::biomeCount,
        ByteBufCodecs.holderRegistry(Registries.BIOME).apply(ByteBufCodecs.list()),
        Habitat::biomes,
        Habitat::new
    );
}
