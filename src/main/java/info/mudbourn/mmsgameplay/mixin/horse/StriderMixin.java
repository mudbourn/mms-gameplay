package info.mudbourn.mmsgameplay.mixin.horse;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import info.mudbourn.mmsgameplay.horse.StriderBond;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Strider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Strider.class)
public abstract class StriderMixin extends Animal implements OwnableEntity {

    @Unique
    private static final float BACKWARD = 0.25F;

    private StriderMixin(EntityType<? extends Animal> type, Level level) {
        super(type, level);
    }

    @Override
    public @Nullable EntityReference<LivingEntity> getOwnerReference() {
        return StriderBond.owner((Strider) (Object) this);
    }

    @Inject(
        method = "mobInteract",
        at = @At("HEAD"),
        cancellable = true
    )
    private void mmsGameplay$eat(
        Player player,
        InteractionHand hand,
        CallbackInfoReturnable<InteractionResult> cir
    ) {
        Strider strider = (Strider) (Object) this;
        ItemStack stack = player.getItemInHand(hand);
        if (strider.isFood(stack) && StriderBond.wantsFood(strider)) {
            cir.setReturnValue(StriderBond.feed(
                strider,
                player,
                stack
            ));
        }
    }

    @ModifyReturnValue(
        method = "getControllingPassenger",
        at = @At("RETURN")
    )
    private @Nullable LivingEntity mmsGameplay$obeyRider(@Nullable LivingEntity controller) {
        boolean steered = this.isSaddled() && StriderBond.isOwned((Strider) (Object) this);

        return steered && this.getFirstPassenger() instanceof Player rider ? rider : controller;
    }

    @ModifyReturnValue(
        method = "getRiddenInput",
        at = @At("RETURN")
    )
    private Vec3 mmsGameplay$steerFreely(
        Vec3 input,
        @Local(argsOnly = true) Player rider
    ) {
        if (rider.isHolding(Items.WARPED_FUNGUS_ON_A_STICK)) {
            return input;
        }

        return new Vec3(
            rider.xxa * 0.5F,
            0.0D,
            rider.zza > 0.0F ? rider.zza : rider.zza * BACKWARD
        );
    }

    @ModifyReturnValue(
        method = "getRiddenSpeed",
        at = @At("RETURN")
    )
    private float mmsGameplay$quicken(float speed) {
        return StriderBond.isOwned((Strider) (Object) this)
            ? (float) this.getAttributeValue(Attributes.MOVEMENT_SPEED)
            : speed;
    }

    @Inject(
        method = "tick",
        at = @At("TAIL")
    )
    private void mmsGameplay$shieldRiders(CallbackInfo ci) {
        if (!this.level().isClientSide()) {
            StriderBond.shieldRiders((Strider) (Object) this);
        }
    }
}
