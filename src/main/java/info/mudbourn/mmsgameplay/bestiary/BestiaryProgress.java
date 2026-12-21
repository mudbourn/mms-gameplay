package info.mudbourn.mmsgameplay.bestiary;

import info.mudbourn.mmsgameplay.MmsGameplay;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.EntityType;

public record BestiaryProgress(Map<EntityType<?>, Integer> kills) implements CustomPacketPayload {

    public static final Type<BestiaryProgress> TYPE = new Type<>(MmsGameplay.id("bestiary_progress"));
    static final StreamCodec<RegistryFriendlyByteBuf, BestiaryProgress> CODEC = StreamCodec.composite(
        ByteBufCodecs.map(
            HashMap::new,
            ByteBufCodecs.registry(Registries.ENTITY_TYPE),
            ByteBufCodecs.VAR_INT
        ),
        BestiaryProgress::kills,
        BestiaryProgress::new
    );

    @Override
    public Type<BestiaryProgress> type() {
        return TYPE;
    }
}
