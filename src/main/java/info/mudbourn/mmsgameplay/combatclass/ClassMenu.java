package info.mudbourn.mmsgameplay.combatclass;

import info.mudbourn.mmsgameplay.MmsGameplay;
import java.util.List;
import java.util.Optional;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.ItemStack;

public record ClassMenu(List<Entry> classes, Optional<ClassPick> picked) implements CustomPacketPayload {

    public record Entry(String id, ItemStack icon, List<Choice> choices) {

        private static final StreamCodec<RegistryFriendlyByteBuf, Entry> CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8,
            Entry::id,
            ItemStack.OPTIONAL_STREAM_CODEC,
            Entry::icon,
            Choice.CODEC.apply(ByteBufCodecs.list()),
            Entry::choices,
            Entry::new
        );
    }

    public record Choice(String id, ItemStack icon, Gear gear, Optional<Gear> staff) {

        private static final StreamCodec<RegistryFriendlyByteBuf, Choice> CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8,
            Choice::id,
            ItemStack.OPTIONAL_STREAM_CODEC,
            Choice::icon,
            Gear.CODEC,
            Choice::gear,
            ByteBufCodecs.optional(Gear.CODEC),
            Choice::staff,
            Choice::new
        );
    }

    public record Gear(List<ItemStack> kit, List<ItemStack> tiers) {

        private static final StreamCodec<RegistryFriendlyByteBuf, Gear> CODEC = StreamCodec.composite(
            ItemStack.OPTIONAL_LIST_STREAM_CODEC,
            Gear::kit,
            ItemStack.OPTIONAL_LIST_STREAM_CODEC,
            Gear::tiers,
            Gear::new
        );
    }

    public static final Type<ClassMenu> TYPE = new Type<>(MmsGameplay.id("class_menu"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ClassMenu> CODEC = StreamCodec.composite(
        Entry.CODEC.apply(ByteBufCodecs.list()),
        ClassMenu::classes,
        ByteBufCodecs.optional(ClassPick.STREAM_CODEC),
        ClassMenu::picked,
        ClassMenu::new
    );

    @Override
    public Type<ClassMenu> type() {
        return TYPE;
    }
}
