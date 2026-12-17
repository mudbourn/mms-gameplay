package info.mudbourn.mmsgameplay.mixin.golem;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import info.mudbourn.mmsgameplay.golem.LastItemHolder;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.animal.golem.CopperGolem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CopperGolem.class)
public abstract class CopperGolemMixin implements LastItemHolder {

    @Unique
    private ItemStack mmsGameplay$lastItemStack = ItemStack.EMPTY;

    @Override
    public ItemStack mmsGameplay$getLastItemStack() {
        return this.mmsGameplay$lastItemStack;
    }

    @Override
    public void mmsGameplay$setLastItemStack(ItemStack stack) {
        this.mmsGameplay$lastItemStack = stack;
    }

    @Inject(
        method = "mobInteract",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/animal/golem/CopperGolem;setItemInHand(Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/item/ItemStack;)V",
            shift = At.Shift.AFTER
        )
    )
    private void mmsGameplay$forgetLastItem(CallbackInfoReturnable<InteractionResult> cir) {
        this.mmsGameplay$lastItemStack = ItemStack.EMPTY;
    }

    @Inject(
        method = "setupAnimationStates",
        at = @At("HEAD")
    )
    private void mmsGameplay$speedUpAnimations(CallbackInfo ci) {
        CopperGolem golem = (CopperGolem) (Object) this;

        mmsGameplay$speedUp(golem.getIdleAnimationState());
        mmsGameplay$speedUp(golem.getInteractionGetItemAnimationState());
        mmsGameplay$speedUp(golem.getInteractionGetNoItemAnimationState());
        mmsGameplay$speedUp(golem.getInteractionDropItemAnimationState());
        mmsGameplay$speedUp(golem.getInteractionDropNoItemAnimationState());
    }

    @ModifyExpressionValue(
        method = "setupAnimationStates",
        at = @At(
            value = "CONSTANT",
            args = "floatValue=10.0F"
        )
    )
    private float mmsGameplay$headSpinDelay(float original) {
        return 5.0F;
    }

    @ModifyExpressionValue(
        method = "setupAnimationStates",
        at = @At(
            value = "CONSTANT",
            args = "intValue=200"
        )
    )
    private int mmsGameplay$idleMin(int original) {
        return 100;
    }

    @ModifyExpressionValue(
        method = "setupAnimationStates",
        at = @At(
            value = "CONSTANT",
            args = "intValue=240"
        )
    )
    private int mmsGameplay$idleMax(int original) {
        return 120;
    }

    @Unique
    private static void mmsGameplay$speedUp(AnimationState state) {
        if (state.isStarted()) {
            state.fastForward(
                1,
                1.0F
            );
        }
    }
}
