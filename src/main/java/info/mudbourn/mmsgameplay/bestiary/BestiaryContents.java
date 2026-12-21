package info.mudbourn.mmsgameplay.bestiary;

import info.mudbourn.mmsgameplay.MmsGameplay;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record BestiaryContents(
    int revision,
    List<MobEntry> entries
) implements CustomPacketPayload {

    public static final Type<BestiaryContents> TYPE = new Type<>(MmsGameplay.id("bestiary_contents"));
    static final StreamCodec<RegistryFriendlyByteBuf, BestiaryContents> CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_INT,
        BestiaryContents::revision,
        MobEntry.CODEC.apply(ByteBufCodecs.list()),
        BestiaryContents::entries,
        BestiaryContents::new
    );

    @Override
    public Type<BestiaryContents> type() {
        return TYPE;
    }
}
