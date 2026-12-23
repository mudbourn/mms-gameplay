package info.mudbourn.mmsgameplay.mixin.storage;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import info.mudbourn.mmsgameplay.storage.MountStorage;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMountMenuMixin {

    @ModifyExpressionValue(
        method = "openHorseInventory",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/animal/equine/AbstractHorse;getInventoryColumns()I"
        )
    )
    private int mmsGameplay$sendSlots(
        int columns,
        @Local(argsOnly = true) AbstractHorse mount
    ) {
        return MountStorage.hasTier(mount) ? MountStorage.slots(mount) : columns;
    }
}
