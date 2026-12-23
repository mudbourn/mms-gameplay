package info.mudbourn.mmsgameplay.mixin.horse;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import info.mudbourn.mmsgameplay.horse.HorseToughness;
import info.mudbourn.mmsgameplay.horse.SecondSeat;
import info.mudbourn.mmsgameplay.horse.Slope;
import info.mudbourn.mmsgameplay.horse.UndeadHorses;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractHorse.class)
public abstract class AbstractHorseMixin extends Animal {

    private AbstractHorseMixin(EntityType<? extends Animal> type, Level level) {
        super(type, level);
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return super.canAddPassenger(passenger)
            || SecondSeat.isFree((AbstractHorse) (Object) this, passenger);
    }

    @Inject(
        method = "mobInteract",
        at = @At("HEAD"),
        cancellable = true
    )
    private void mmsGameplay$takeSecondSeat(
        Player player,
        InteractionHand hand,
        CallbackInfoReturnable<InteractionResult> cir
    ) {
        AbstractHorse horse = (AbstractHorse) (Object) this;
        if (player.isSecondaryUseActive() || !SecondSeat.isFree(horse, player)) {
            return;
        }

        if (!horse.level().isClientSide()) {
            player.startRiding(horse);
        }

        cir.setReturnValue(InteractionResult.SUCCESS);
    }

    @ModifyReturnValue(
        method = "getPassengerAttachmentPoint",
        at = @At("RETURN")
    )
    private Vec3 mmsGameplay$spaceRiders(
        Vec3 seat,
        @Local(argsOnly = true) Entity passenger,
        @Local(argsOnly = true) float scale
    ) {
        return seat.add(SecondSeat.offset(
            (AbstractHorse) (Object) this,
            passenger,
            scale
        ));
    }

    @ModifyReturnValue(
        method = "getRiddenRotation",
        at = @At("RETURN")
    )
    private Vec2 mmsGameplay$faceSlope(Vec2 rotation) {
        return new Vec2(
            rotation.x,
            Slope.guide(this, rotation.y)
        );
    }

    @Inject(
        method = "tick",
        at = @At("TAIL")
    )
    private void mmsGameplay$upgradeUndead(CallbackInfo ci) {
        AbstractHorse horse = (AbstractHorse) (Object) this;
        if (!horse.level().isClientSide()) {
            UndeadHorses.upgrade(horse);
        }
    }

    @ModifyVariable(
        method = "hurtServer",
        at = @At("HEAD"),
        argsOnly = true
    )
    private float mmsGameplay$scaleDamage(
        float damage,
        @Local(argsOnly = true) DamageSource source
    ) {
        return HorseToughness.scaleDamage(
            (AbstractHorse) (Object) this,
            source,
            damage
        );
    }
}
