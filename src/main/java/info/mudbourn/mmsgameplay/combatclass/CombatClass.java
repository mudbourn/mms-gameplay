package info.mudbourn.mmsgameplay.combatclass;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public record CombatClass(
    int order,
    Identifier icon,
    List<TagKey<Item>> mainHand,
    List<TagKey<Item>> offHand,
    List<Buff> buffs,
    List<Option> options
) {

    private static final Codec<List<TagKey<Item>>> GEAR = TagKey.codec(Registries.ITEM).listOf();

    public static final Codec<CombatClass> CODEC = RecordCodecBuilder.create(instance -> instance
        .group(
            Codec.INT.fieldOf("order").forGetter(CombatClass::order),
            Identifier.CODEC.fieldOf("icon").forGetter(CombatClass::icon),
            GEAR.fieldOf("main_hand").forGetter(CombatClass::mainHand),
            GEAR
                .optionalFieldOf(
                    "off_hand",
                    List.of()
                )
                .forGetter(CombatClass::offHand),
            Buff.CODEC.listOf().fieldOf("buffs").forGetter(CombatClass::buffs),
            Option.CODEC.listOf().fieldOf("options").forGetter(CombatClass::options)
        )
        .apply(
            instance,
            CombatClass::new
        ));

    public boolean foughtBy(Player player) {
        return holds(
            player.getMainHandItem(),
            mainHand
        ) && (offHand.isEmpty() || holds(
            player.getOffhandItem(),
            offHand
        ));
    }

    private static boolean holds(ItemStack stack, List<TagKey<Item>> gear) {
        return gear.stream().anyMatch(stack::is);
    }

    static ItemStack stack(Identifier item, int count) {
        return BuiltInRegistries.ITEM
            .getOptional(item)
            .map(found -> new ItemStack(
                found,
                count
            ))
            .orElse(ItemStack.EMPTY);
    }

    public record Buff(Identifier attribute, double amount, AttributeModifier.Operation operation) {

        static final Codec<Buff> CODEC = RecordCodecBuilder.create(instance -> instance
            .group(
                Identifier.CODEC.fieldOf("attribute").forGetter(Buff::attribute),
                Codec.DOUBLE.fieldOf("amount").forGetter(Buff::amount),
                AttributeModifier.Operation.CODEC.fieldOf("operation").forGetter(Buff::operation)
            )
            .apply(
                instance,
                Buff::new
            ));
    }

    public record Option(
        String id,
        Identifier icon,
        List<Piece> items,
        Optional<Book> book,
        List<Identifier> tiers,
        Optional<Staff> staff
    ) {

        static final Codec<Option> CODEC = RecordCodecBuilder.create(instance -> instance
            .group(
                Codec.STRING.fieldOf("id").forGetter(Option::id),
                Identifier.CODEC.fieldOf("icon").forGetter(Option::icon),
                Piece.CODEC.listOf().fieldOf("items").forGetter(Option::items),
                Book.CODEC.optionalFieldOf("book").forGetter(Option::book),
                Identifier.CODEC.listOf().fieldOf("tiers").forGetter(Option::tiers),
                Staff.CODEC.optionalFieldOf("staff").forGetter(Option::staff)
            )
            .apply(
                instance,
                Option::new
            ));

        boolean available() {
            return BuiltInRegistries.ITEM.containsKey(items.getFirst().item());
        }

        Optional<Option> withStaff() {
            return staff
                .filter(found -> BuiltInRegistries.ITEM.containsKey(found.item()))
                .map(this::holding);
        }

        private Option holding(Staff held) {
            List<Piece> kit = new ArrayList<>(items);

            kit.set(
                0,
                new Piece(
                    held.item(),
                    1,
                    Optional.empty()
                )
            );

            return new Option(
                id,
                icon,
                kit,
                book,
                held.tiers(),
                staff
            );
        }
    }

    public record Staff(Identifier item, List<Identifier> tiers) {

        static final Codec<Staff> CODEC = RecordCodecBuilder.create(instance -> instance
            .group(
                Identifier.CODEC.fieldOf("item").forGetter(Staff::item),
                Identifier.CODEC.listOf().fieldOf("tiers").forGetter(Staff::tiers)
            )
            .apply(
                instance,
                Staff::new
            ));
    }

    public record Piece(Identifier item, int count, Optional<EquipmentSlot> slot) {

        static final Codec<Piece> CODEC = RecordCodecBuilder.create(instance -> instance
            .group(
                Identifier.CODEC.fieldOf("item").forGetter(Piece::item),
                Codec.INT
                    .optionalFieldOf(
                        "count",
                        1
                    )
                    .forGetter(Piece::count),
                EquipmentSlot.CODEC.optionalFieldOf("slot").forGetter(Piece::slot)
            )
            .apply(
                instance,
                Piece::new
            ));

        ItemStack stack() {
            return CombatClass.stack(
                item,
                count
            );
        }
    }

    public record Book(Identifier pool, List<Identifier> spells) {

        static final Codec<Book> CODEC = RecordCodecBuilder.create(instance -> instance
            .group(
                Identifier.CODEC.fieldOf("pool").forGetter(Book::pool),
                Identifier.CODEC.listOf().fieldOf("spells").forGetter(Book::spells)
            )
            .apply(
                instance,
                Book::new
            ));
    }
}
