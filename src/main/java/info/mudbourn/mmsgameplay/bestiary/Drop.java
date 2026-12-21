package info.mudbourn.mmsgameplay.bestiary;

import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;

public record Drop(
    List<Holder<Item>> choices,
    int min,
    int max,
    int limits
) {

    public static final int PLAYER_KILL = 1;
    public static final int CHANCE = 2;
    public static final int SPECIAL = 4;

    static final StreamCodec<RegistryFriendlyByteBuf, Drop> CODEC = StreamCodec.composite(
        ByteBufCodecs.holderRegistry(Registries.ITEM).apply(ByteBufCodecs.list()),
        Drop::choices,
        ByteBufCodecs.VAR_INT,
        Drop::min,
        ByteBufCodecs.VAR_INT,
        Drop::max,
        ByteBufCodecs.VAR_INT,
        Drop::limits,
        Drop::new
    );

    public boolean needs(int limit) {
        return (limits & limit) != 0;
    }

    Drop scaled(DropCount rolls, int extraLimits) {
        return new Drop(
            choices,
            min * Math.max(
                0,
                rolls.min()
            ),
            max * rolls.max(),
            limits | extraLimits
        );
    }
}
