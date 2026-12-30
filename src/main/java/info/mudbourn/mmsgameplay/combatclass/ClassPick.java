package info.mudbourn.mmsgameplay.combatclass;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import info.mudbourn.mmsgameplay.MmsGameplay;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record ClassPick(String combatClass, String option, boolean staff) implements CustomPacketPayload {

    public static final Type<ClassPick> TYPE = new Type<>(MmsGameplay.id("class_pick"));

    public static final Codec<ClassPick> CODEC = RecordCodecBuilder.create(instance -> instance
        .group(
            Codec.STRING.fieldOf("class").forGetter(ClassPick::combatClass),
            Codec.STRING.fieldOf("option").forGetter(ClassPick::option),
            Codec.BOOL
                .optionalFieldOf(
                    "staff",
                    false
                )
                .forGetter(ClassPick::staff)
        )
        .apply(
            instance,
            ClassPick::new
        ));

    public static final StreamCodec<RegistryFriendlyByteBuf, ClassPick> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.STRING_UTF8,
        ClassPick::combatClass,
        ByteBufCodecs.STRING_UTF8,
        ClassPick::option,
        ByteBufCodecs.BOOL,
        ClassPick::staff,
        ClassPick::new
    );

    @Override
    public Type<ClassPick> type() {
        return TYPE;
    }
}
