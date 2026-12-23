package info.mudbourn.mmsgameplay.mixin.storage;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.ItemStackWithSlot;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.equine.AbstractChestedHorse;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractChestedHorse.class)
public abstract class OldChestMixin extends AbstractHorse {

    @Unique
    private static final String OVERFLOW_KEY = "mms_gameplay:overflow";

    @Unique
    private final List<ItemStack> mmsGameplay$overflow = new ArrayList<>();

    private OldChestMixin(EntityType<? extends AbstractHorse> type, Level level) {
        super(type, level);
    }

    @Override
    public void tick() {
        super.tick();

        if (this.mmsGameplay$overflow.isEmpty() || !(this.level() instanceof ServerLevel level)) {
            return;
        }

        for (ItemStack stack : this.mmsGameplay$overflow) {
            this.spawnAtLocation(
                level,
                stack
            );
        }

        this.mmsGameplay$overflow.clear();
    }

    @Inject(
        method = "addAdditionalSaveData",
        at = @At("TAIL")
    )
    private void mmsGameplay$saveOverflow(ValueOutput output, CallbackInfo ci) {
        if (this.mmsGameplay$overflow.isEmpty()) {
            return;
        }

        ValueOutput.TypedOutputList<ItemStack> items = output.list(
            OVERFLOW_KEY,
            ItemStack.CODEC
        );

        this.mmsGameplay$overflow.forEach(items::add);
    }

    @Inject(
        method = "readAdditionalSaveData",
        at = @At("TAIL")
    )
    private void mmsGameplay$keepOverflow(ValueInput input, CallbackInfo ci) {
        this.mmsGameplay$overflow.clear();

        for (ItemStack stack : input.listOrEmpty(OVERFLOW_KEY, ItemStack.CODEC)) {
            this.mmsGameplay$overflow.add(stack);
        }

        for (ItemStackWithSlot item : input.listOrEmpty("Items", ItemStackWithSlot.CODEC)) {
            if (item.isValidInContainer(this.inventory.getContainerSize())) {
                continue;
            }

            ItemStack left = this.inventory.addItem(item.stack());
            if (!left.isEmpty()) {
                this.mmsGameplay$overflow.add(left);
            }
        }
    }
}
