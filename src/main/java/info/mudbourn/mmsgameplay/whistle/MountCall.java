package info.mudbourn.mmsgameplay.whistle;

import info.mudbourn.mmsgameplay.MmsGameplay;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record MountCall(Optional<UUID> mount) implements CustomPacketPayload {

    public static final Type<MountCall> TYPE = new Type<>(MmsGameplay.id("mount_call"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MountCall> CODEC = StreamCodec.composite(
        ByteBufCodecs.optional(UUIDUtil.STREAM_CODEC),
        MountCall::mount,
        MountCall::new
    );

    @Override
    public Type<MountCall> type() {
        return TYPE;
    }
}
