package info.mudbourn.mmsgameplay.whistle;

import info.mudbourn.mmsgameplay.MmsGameplay;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record MountList(List<Mount> mounts) implements CustomPacketPayload {

    public enum State {

        READY,

        HERE,

        RIDDEN,

        AWAY
    }

    public record Mount(UUID id, String name, Optional<Identifier> type, State state, int distance) {

        private static final StreamCodec<RegistryFriendlyByteBuf, Mount> CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC,
            Mount::id,
            ByteBufCodecs.STRING_UTF8,
            Mount::name,
            ByteBufCodecs.optional(Identifier.STREAM_CODEC),
            Mount::type,
            ByteBufCodecs.idMapper(
                index -> State.values()[index],
                State::ordinal
            ),
            Mount::state,
            ByteBufCodecs.VAR_INT,
            Mount::distance,
            Mount::new
        );
    }

    public static final Type<MountList> TYPE = new Type<>(MmsGameplay.id("mount_list"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MountList> CODEC = Mount.CODEC
        .apply(ByteBufCodecs.list())
        .map(
            MountList::new,
            MountList::mounts
        );

    @Override
    public Type<MountList> type() {
        return TYPE;
    }
}
