package info.mudbourn.mmsgameplay.mixin.storage;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import info.mudbourn.mmsgameplay.storage.MountStorage;
import info.mudbourn.mmsgameplay.storage.StorageRows;
import java.util.function.IntUnaryOperator;
import net.minecraft.world.Container;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.HorseInventoryMenu;
import net.minecraft.world.inventory.MenuType;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(HorseInventoryMenu.class)
public abstract class HorseInventoryMenuMixin extends AbstractContainerMenu {

    private HorseInventoryMenuMixin(@Nullable MenuType<?> type, int id) {
        super(type, id);
    }

    @ModifyVariable(
        method = "<init>",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/inventory/HorseInventoryMenu;addSlot(Lnet/minecraft/world/inventory/Slot;)Lnet/minecraft/world/inventory/Slot;",
            ordinal = 0
        ),
        argsOnly = true,
        ordinal = 1
    )
    private int mmsGameplay$skipColumns(
        int columns,
        @Local(argsOnly = true) AbstractHorse mount
    ) {
        return MountStorage.hasTier(mount) ? 0 : columns;
    }

    @WrapOperation(
        method = "<init>",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/inventory/HorseInventoryMenu;addStandardInventorySlots(Lnet/minecraft/world/Container;II)V"
        )
    )
    private void mmsGameplay$addStorageRows(
        HorseInventoryMenu menu,
        Container playerInventory,
        int left,
        int top,
        Operation<Void> original,
        @Local(argsOnly = true) Container container,
        @Local(argsOnly = true) AbstractHorse mount
    ) {
        int slots = MountStorage.hasTier(mount) ? container.getContainerSize() : 0;

        StorageRows.add(
            container,
            slots,
            IntUnaryOperator.identity(),
            this::addSlot
        );

        original.call(
            menu,
            playerInventory,
            left,
            top + StorageRows.extraHeight(slots)
        );
    }
}
