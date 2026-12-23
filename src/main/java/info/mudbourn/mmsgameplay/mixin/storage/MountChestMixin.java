package info.mudbourn.mmsgameplay.mixin.storage;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import info.mudbourn.mmsgameplay.storage.ChestCarrier;
import info.mudbourn.mmsgameplay.storage.MountStorage;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.ItemStackWithSlot;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractHorse.class)
public abstract class MountChestMixin extends Animal implements ChestCarrier {

    @Unique
    private static final String CHEST_KEY = "mms_gameplay:chested";

    @Unique
    private static final String ITEMS_KEY = "mms_gameplay:chest_items";

    @Shadow
    protected SimpleContainer inventory;

    @Unique
    private boolean mmsGameplay$chest;

    private MountChestMixin(EntityType<? extends Animal> type, Level level) {
        super(type, level);
    }

    @Shadow
    protected abstract void createInventory();

    @Override
    public boolean mmsGameplay$hasChest() {
        return this.mmsGameplay$chest;
    }

    @Override
    public void mmsGameplay$setChest(boolean chest) {
        this.mmsGameplay$chest = chest;
        this.createInventory();
    }

    @ModifyReturnValue(
        method = "getInventorySize",
        at = @At("RETURN")
    )
    private int mmsGameplay$useTier(int size) {
        AbstractHorse mount = (AbstractHorse) (Object) this;

        return MountStorage.hasTier(mount) ? MountStorage.slots(mount) : size;
    }

    @Inject(
        method = "addAdditionalSaveData",
        at = @At("TAIL")
    )
    private void mmsGameplay$saveChest(ValueOutput output, CallbackInfo ci) {
        if (!this.mmsGameplay$chest) {
            return;
        }

        output.putBoolean(CHEST_KEY, true);

        ValueOutput.TypedOutputList<ItemStackWithSlot> items = output.list(
            ITEMS_KEY,
            ItemStackWithSlot.CODEC
        );

        for (int slot = 0; slot < this.inventory.getContainerSize(); slot++) {
            ItemStack stack = this.inventory.getItem(slot);
            if (!stack.isEmpty()) {
                items.add(new ItemStackWithSlot(
                    slot,
                    stack
                ));
            }
        }
    }

    @Inject(
        method = "readAdditionalSaveData",
        at = @At("TAIL")
    )
    private void mmsGameplay$loadChest(ValueInput input, CallbackInfo ci) {
        if (!MountStorage.needsOwnChest((AbstractHorse) (Object) this)) {
            return;
        }

        this.mmsGameplay$setChest(input.getBooleanOr(CHEST_KEY, false));

        for (ItemStackWithSlot item : input.listOrEmpty(ITEMS_KEY, ItemStackWithSlot.CODEC)) {
            if (item.isValidInContainer(this.inventory.getContainerSize())) {
                this.inventory.setItem(
                    item.slot(),
                    item.stack()
                );
            }
        }
    }

    @Inject(
        method = "dropEquipment",
        at = @At("TAIL")
    )
    private void mmsGameplay$dropChest(ServerLevel level, CallbackInfo ci) {
        if (this.mmsGameplay$chest) {
            this.spawnAtLocation(
                level,
                Items.CHEST
            );

            this.mmsGameplay$chest = false;
        }
    }
}
