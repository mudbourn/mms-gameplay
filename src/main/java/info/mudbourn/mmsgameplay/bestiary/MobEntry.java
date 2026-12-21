package info.mudbourn.mmsgameplay.bestiary;

import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;

public record MobEntry(
    EntityType<?> type,
    Disposition disposition,
    float health,
    float damage,
    float armor,
    List<Habitat> habitats,
    List<Identifier> structures,
    List<Drop> drops
) {

    static final StreamCodec<RegistryFriendlyByteBuf, MobEntry> CODEC = StreamCodec.composite(
        ByteBufCodecs.registry(Registries.ENTITY_TYPE),
        MobEntry::type,
        Disposition.CODEC,
        MobEntry::disposition,
        ByteBufCodecs.FLOAT,
        MobEntry::health,
        ByteBufCodecs.FLOAT,
        MobEntry::damage,
        ByteBufCodecs.FLOAT,
        MobEntry::armor,
        Habitat.CODEC.apply(ByteBufCodecs.list()),
        MobEntry::habitats,
        Identifier.STREAM_CODEC.apply(ByteBufCodecs.list()),
        MobEntry::structures,
        Drop.CODEC.apply(ByteBufCodecs.list()),
        MobEntry::drops,
        MobEntry::new
    );
}
