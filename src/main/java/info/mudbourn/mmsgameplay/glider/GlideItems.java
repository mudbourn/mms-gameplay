package info.mudbourn.mmsgameplay.glider;

import info.mudbourn.mmsgameplay.MmsGameplay;
import java.util.function.Function;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.DyedItemColor;
import org.jspecify.annotations.Nullable;

public final class GlideItems {

    public static final WindInABottleItem WIND_IN_A_BOTTLE = register(
        "wind_in_a_bottle",
        new Item.Properties().stacksTo(8),
        properties -> new WindInABottleItem(properties, true)
    );

    public static final WindInABottleItem INFINITE_WIND_IN_A_BOTTLE = register(
        "infinite_wind_in_a_bottle",
        new Item.Properties().stacksTo(1),
        properties -> new WindInABottleItem(properties, false)
    );

    public static final HangGliderItem HANG_GLIDER = register(
        "hang_glider",
        gliderProperties(300, null),
        HangGliderItem::new
    );

    public static final HangGliderItem CHERRY_HANG_GLIDER = register(
        "cherry_hang_glider",
        gliderProperties(400, ParticleTypes.CHERRY_LEAVES),
        HangGliderItem::new
    );

    public static final HangGliderItem SCULK_HANG_GLIDER = register(
        "sculk_hang_glider",
        gliderProperties(400, ParticleTypes.SCULK_CHARGE_POP),
        HangGliderItem::new
    );

    public static final HangGliderItem AZALEA_HANG_GLIDER = register(
        "azalea_hang_glider",
        gliderProperties(400, ParticleTypes.SPORE_BLOSSOM_AIR),
        HangGliderItem::new
    );

    public static final HangGliderItem TATER_HANG_GLIDER = register(
        "tater_hang_glider",
        gliderProperties(-1, null).rarity(Rarity.EPIC),
        HangGliderItem::new
    );

    public static final HangGliderItem PHANTOM_HANG_GLIDER = register(
        "phantom_hang_glider",
        gliderProperties(400, ParticleTypes.MYCELIUM),
        HangGliderItem::new
    );

    private GlideItems() {}

    public static void register() {
        Registry.register(
            BuiltInRegistries.CREATIVE_MODE_TAB,
            MmsGameplay.id("hang_gliders"),
            CreativeModeTab.builder(CreativeModeTab.Row.BOTTOM, -1)
                .icon(HANG_GLIDER::getDefaultInstance)
                .title(Component.translatable("itemgroup.mms_gameplay.hang_gliders"))
                .displayItems((context, entries) -> {
                    entries.accept(HANG_GLIDER);

                    for (DyeColor color : DyeColor.values()) {
                        if (color == DyeColor.WHITE) {
                            continue;
                        }

                        ItemStack glider = HANG_GLIDER.getDefaultInstance();

                        glider.set(
                            DataComponents.DYED_COLOR,
                            new DyedItemColor(color.getTextureDiffuseColor())
                        );

                        entries.accept(glider);
                    }

                    entries.accept(CHERRY_HANG_GLIDER);

                    entries.accept(SCULK_HANG_GLIDER);

                    entries.accept(AZALEA_HANG_GLIDER);

                    entries.accept(PHANTOM_HANG_GLIDER);

                    entries.accept(TATER_HANG_GLIDER);

                    entries.accept(WIND_IN_A_BOTTLE);

                    entries.accept(INFINITE_WIND_IN_A_BOTTLE);
                })
                .build()
        );

        UseEntityCallback.EVENT.register(WIND_IN_A_BOTTLE::useOnEntityEvent);
    }

    private static Item.Properties gliderProperties(int durability, @Nullable ParticleOptions particle) {
        Item.Properties properties = new Item.Properties()
            .enchantable(8)
            .repairable(Items.PHANTOM_MEMBRANE)
            .rarity(particle != null ? Rarity.UNCOMMON : Rarity.COMMON);

        if (particle != null) {
            properties.component(
                GlideDataComponents.PARTICLE_EFFECT,
                particle
            );
        }

        if (durability > 0) {
            properties.durability(durability);
        }

        return properties;
    }

    private static <T extends Item> T register(String path, Item.Properties properties, Function<Item.Properties, T> factory) {
        Identifier id = MmsGameplay.id(path);

        T item = factory.apply(properties.setId(ResourceKey.create(Registries.ITEM, id)));

        return Registry.register(
            BuiltInRegistries.ITEM,
            id,
            item
        );
    }
}
