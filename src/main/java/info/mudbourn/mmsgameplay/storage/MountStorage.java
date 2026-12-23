package info.mudbourn.mmsgameplay.storage;

import java.util.Map;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.equine.AbstractChestedHorse;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class MountStorage {

    private static final Map<EntityType<?>, Integer> SLOTS = Map.of(
        EntityTypes.MULE, 9,
        EntityTypes.DONKEY, 14,
        EntityTypes.LLAMA, 18,
        EntityTypes.TRADER_LLAMA, 18,
        EntityTypes.HORSE, 20,
        EntityTypes.CAMEL, 23
    );

    private MountStorage() {}

    public static void register() {
        UseEntityCallback.EVENT.register((player, level, hand, entity, hit) -> addChest(
            player,
            entity,
            player.getItemInHand(hand)
        ));
    }

    public static boolean hasTier(Entity mount) {
        return SLOTS.containsKey(mount.getType());
    }

    public static int slots(AbstractHorse mount) {
        return hasChest(mount) ? SLOTS.getOrDefault(mount.getType(), 0) : 0;
    }

    public static boolean needsOwnChest(AbstractHorse mount) {
        return hasTier(mount) && !(mount instanceof AbstractChestedHorse);
    }

    private static boolean hasChest(AbstractHorse mount) {
        return mount instanceof AbstractChestedHorse chested
            ? chested.hasChest()
            : ((ChestCarrier) mount).mmsGameplay$hasChest();
    }

    private static InteractionResult addChest(Player player, Entity entity, ItemStack stack) {
        if (player.level().isClientSide()
            || player.isSpectator()
            || player.isSecondaryUseActive()
            || !stack.is(Items.CHEST)
            || !(entity instanceof AbstractHorse mount)
            || !needsOwnChest(mount)
            || !mount.isAlive()
            || mount.isBaby()
            || !mount.isTamed()
            || mount.isVehicle()
            || hasChest(mount)) {
            return InteractionResult.PASS;
        }

        stack.consume(1, player);

        ((ChestCarrier) mount).mmsGameplay$setChest(true);

        mount.playSound(SoundEvents.DONKEY_CHEST);

        return InteractionResult.SUCCESS_SERVER;
    }
}
