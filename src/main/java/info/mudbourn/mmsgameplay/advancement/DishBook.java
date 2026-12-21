package info.mudbourn.mmsgameplay.advancement;

import com.mojang.serialization.Codec;
import info.mudbourn.mmsgameplay.MmsGameplay;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.AbstractCraftingMenu;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import net.minecraft.world.inventory.SmokerMenu;
import net.minecraft.world.item.ItemStack;

public final class DishBook {

    private static final int DISHES_GOAL = 10;
    private static final AttachmentType<List<String>> DISHES = AttachmentRegistry.create(
        MmsGameplay.id("cooked_dishes"),
        builder -> builder
            .persistent(Codec.STRING.listOf())
            .copyOnDeath()
    );

    private DishBook() {}

    public static void register() {}

    public static void record(
        ServerPlayer player,
        ItemStack dish
    ) {
        if (!dish.has(DataComponents.FOOD)) return;

        recordMethod(player);

        String id = BuiltInRegistries.ITEM.getKey(dish.getItem()).toString();
        List<String> cooked = player.getAttachedOrElse(
            DISHES,
            List.of()
        );

        if (cooked.size() >= DISHES_GOAL || cooked.contains(id)) return;

        List<String> updated = new ArrayList<>(cooked);

        updated.add(id);

        player.setAttached(
            DISHES,
            List.copyOf(updated)
        );

        if (updated.size() >= DISHES_GOAL) CookingAdvancements.TEN_DISHES.grant(player);
    }

    private static void recordMethod(ServerPlayer player) {
        AbstractContainerMenu menu = player.containerMenu;

        if (menu instanceof AbstractCraftingMenu) CookingAdvancements.CRAFTED.grant(player);

        if (menu instanceof AbstractFurnaceMenu) CookingAdvancements.COOKED.grant(player);

        if (menu instanceof SmokerMenu) CookingAdvancements.SMOKED.grant(player);
    }
}
