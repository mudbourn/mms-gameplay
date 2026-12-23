package info.mudbourn.mmsgameplay.mixin.storage;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import info.mudbourn.mmsgameplay.storage.ChestCarrier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.gameevent.GameEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Mob.class)
public abstract class ShearChestMixin {

    @ModifyReturnValue(
        method = "attemptToShearEquipment",
        at = @At("RETURN")
    )
    private boolean mmsGameplay$shearChest(
        boolean sheared,
        @Local(argsOnly = true) Player player,
        @Local(argsOnly = true) InteractionHand hand,
        @Local(argsOnly = true) ItemStack shears
    ) {
        if (sheared
            || !((Object) this instanceof AbstractHorse mount)
            || !(mount.level() instanceof ServerLevel level)
            || !((ChestCarrier) mount).mmsGameplay$hasChest()) {
            return sheared;
        }

        for (ItemStack stack : ((HorseInventoryAccessor) mount).mmsGameplay$getInventory().removeAllItems()) {
            mount.spawnAtLocation(
                level,
                stack
            );
        }

        mount.spawnAtLocation(
            level,
            Items.CHEST
        );

        ((ChestCarrier) mount).mmsGameplay$setChest(false);

        shears.hurtAndBreak(
            1,
            player,
            hand.asEquipmentSlot()
        );

        mount.playSound(SoundEvents.SHEEP_SHEAR);
        mount.gameEvent(GameEvent.SHEAR, player);

        return true;
    }
}
