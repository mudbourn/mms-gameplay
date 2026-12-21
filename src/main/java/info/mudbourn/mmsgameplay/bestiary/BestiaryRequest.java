package info.mudbourn.mmsgameplay.bestiary;

import info.mudbourn.mmsgameplay.MmsGameplay;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record BestiaryRequest(int revision) implements CustomPacketPayload {

    public static final Type<BestiaryRequest> TYPE = new Type<>(MmsGameplay.id("bestiary_request"));
    static final StreamCodec<RegistryFriendlyByteBuf, BestiaryRequest> CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_INT,
        BestiaryRequest::revision,
        BestiaryRequest::new
    );

    @Override
    public Type<BestiaryRequest> type() {
        return TYPE;
    }
}
