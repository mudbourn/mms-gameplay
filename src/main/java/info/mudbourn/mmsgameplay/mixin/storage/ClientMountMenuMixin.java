package info.mudbourn.mmsgameplay.mixin.storage;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import info.mudbourn.mmsgameplay.storage.MountStorage;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ClientPacketListener.class)
public abstract class ClientMountMenuMixin {

    @WrapOperation(
        method = "handleMountScreenOpen",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/inventory/AbstractMountInventoryMenu;getInventorySize(I)I"
        )
    )
    private int mmsGameplay$readSlots(
        int columns,
        Operation<Integer> original,
        @Local Entity mount
    ) {
        return MountStorage.hasTier(mount) ? columns : original.call(columns);
    }
}
