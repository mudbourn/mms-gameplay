package info.mudbourn.mmsgameplay.horse;

import info.mudbourn.mmsgameplay.MmsGameplay;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class TameFood {

    private static final float LEAST_HEALING = 4.0F;

    private static final float HEALTH_SHARE = 0.1F;

    private TameFood() {}

    public static void register() {
        UseEntityCallback.EVENT.register((player, level, hand, entity, hit) -> feed(
            player,
            entity,
            player.getItemInHand(hand)
        ));
    }

    private static InteractionResult feed(
        Player player,
        Entity entity,
        ItemStack stack
    ) {
        if (player.isSpectator()
            || stack.isEmpty()
            || !(entity instanceof TamableAnimal mount)
            || !mount.isAlive()
            || !mount.isTame()
            || mount.getHealth() >= mount.getMaxHealth()
            || !stack.is(foodOf(mount))) {
            return InteractionResult.PASS;
        }

        if (!mount.level().isClientSide()) {
            stack.consume(1, player);
            mount.heal(Math.max(LEAST_HEALING, mount.getMaxHealth() * HEALTH_SHARE));
            mount.playSound(SoundEvents.GENERIC_EAT.value());
        }

        return InteractionResult.SUCCESS;
    }

    private static TagKey<Item> foodOf(Entity mount) {
        Identifier type = BuiltInRegistries.ENTITY_TYPE.getKey(mount.getType());

        return TagKey.create(
            Registries.ITEM,
            MmsGameplay.id("tame_food/" + type.getNamespace() + "/" + type.getPath())
        );
    }
}
