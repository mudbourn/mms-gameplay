package info.mudbourn.mmsgameplay.mixin.naturalist;

import com.crispytwig.naturalist.world.entity.animal.elephant.Elephant;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import info.mudbourn.mmsgameplay.horse.ElephantCharge;
import info.mudbourn.mmsgameplay.horse.MountGait;
import info.mudbourn.mmsgameplay.storage.ElephantChest;
import info.mudbourn.mmsgameplay.storage.ElephantMenu;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HasCustomInventoryScreen;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Elephant.class)
public abstract class ElephantMixin extends TamableAnimal implements ElephantChest, HasCustomInventoryScreen {

    @Unique
    private static final int SPRINTING_FLAG = 3;

    @Shadow
    @Final
    private SimpleContainer inventory;

    @Unique
    private Vec3 mmsGameplay$lastPosition = Vec3.ZERO;

    private ElephantMixin(EntityType<? extends TamableAnimal> type, Level level) {
        super(type, level);
    }

    @Shadow
    public abstract boolean isChested();

    @Override
    public boolean mmsGameplay$isChested() {
        return this.isChested();
    }

    @Override
    public void openCustomInventoryScreen(Player player) {
        if (player instanceof ServerPlayer viewer && this.isTame()) {
            ElephantMenu.open(
                viewer,
                this,
                this.inventory,
                this.isChested()
            );
        }
    }

    @ModifyConstant(
        method = "<init>",
        constant = @Constant(intValue = 27)
    )
    private int mmsGameplay$growChest(int size) {
        return ElephantMenu.CONTAINER_SIZE;
    }

    @Inject(
        method = "openCustomInventory",
        at = @At("HEAD"),
        cancellable = true
    )
    private void mmsGameplay$openStorage(Player player, CallbackInfo ci) {
        this.openCustomInventoryScreen(player);

        ci.cancel();
    }

    @Inject(
        method = "mobInteract",
        at = @At(
            value = "INVOKE",
            target = "Lcom/crispytwig/naturalist/world/entity/animal/elephant/Elephant;setChested(Z)V",
            ordinal = 0
        )
    )
    private void mmsGameplay$emptyExtraSlots(
        Player player,
        InteractionHand hand,
        CallbackInfoReturnable<InteractionResult> cir
    ) {
        if (!(this.level() instanceof ServerLevel level)) {
            return;
        }

        for (int slot = ElephantMenu.FIRST_EXTRA_SLOT; slot < this.inventory.getContainerSize(); slot++) {
            this.spawnAtLocation(
                level,
                this.inventory.removeItemNoUpdate(slot)
            );
        }
    }

    @WrapOperation(
        method = "customServerAiStep",
        at = @At(
            value = "INVOKE",
            target = "Lcom/crispytwig/naturalist/world/entity/animal/elephant/Elephant;setSprinting(Z)V",
            ordinal = 0
        )
    )
    private void mmsGameplay$showCharge(
        Elephant elephant,
        boolean sprinting,
        Operation<Void> original
    ) {
        original.call(
            elephant,
            sprinting
        );

        this.setSharedFlag(
            SPRINTING_FLAG,
            MountGait.isGalloping(this)
        );
    }

    @Inject(
        method = "tick",
        at = @At("TAIL")
    )
    private void mmsGameplay$charge(CallbackInfo ci) {
        if (this.level().isClientSide()) {
            return;
        }

        ElephantCharge.update(
            this,
            this.position().subtract(this.mmsGameplay$lastPosition)
        );

        this.mmsGameplay$lastPosition = this.position();
    }
}
