package info.mudbourn.mmsgameplay.horse;

import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class CamelOwners {

    private CamelOwners() {}

    public static void register() {
        UseEntityCallback.EVENT.register((player, level, hand, entity, hit) -> feed(
            player,
            entity,
            player.getItemInHand(hand)
        ));
    }

    private static InteractionResult feed(Player player, Entity entity, ItemStack food) {
        if (player.level().isClientSide()
            || player.isSpectator()
            || !(entity instanceof Camel camel)
            || !camel.isAlive()
            || camel.isBaby()
            || camel.getOwnerReference() != null
            || !camel.isFood(food)) {
            return InteractionResult.PASS;
        }

        food.consume(1, player);
        camel.setPersistenceRequired();
        camel.tameWithName(player);

        return InteractionResult.SUCCESS_SERVER;
    }
}
