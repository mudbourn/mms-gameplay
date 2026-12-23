package info.mudbourn.mmsgameplay.mixin.horse;

import com.llamalad7.mixinextras.sugar.Local;
import info.mudbourn.mmsgameplay.horse.MountStance;
import info.mudbourn.mmsgameplay.horse.StanceCarrier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractHorse.class)
public abstract class MountStanceMixin extends Animal implements StanceCarrier {

    @Unique
    private final MountStance mmsGameplay$stance = new MountStance((AbstractHorse) (Object) this);

    private MountStanceMixin(EntityType<? extends Animal> type, Level level) {
        super(type, level);
    }

    @Override
    public MountStance mmsGameplay$getStance() {
        return this.mmsGameplay$stance;
    }

    @ModifyVariable(
        method = "positionRider",
        at = @At("HEAD"),
        argsOnly = true
    )
    private Entity.MoveFunction mmsGameplay$tiltSeat(
        Entity.MoveFunction move,
        @Local(argsOnly = true) Entity passenger
    ) {
        if (!this.level().isClientSide()) {
            return move;
        }

        Vec3 grip = passenger.getVehicleAttachmentPoint(this);

        return (rider, x, y, z) -> {
            Vec3 seat = this.mmsGameplay$stance
                .moveSeat(new Vec3(x, y, z).add(grip))
                .subtract(grip);

            move.accept(
                rider,
                seat.x,
                seat.y,
                seat.z
            );
        };
    }

    @Inject(
        method = "tick",
        at = @At("TAIL")
    )
    private void mmsGameplay$feelGround(CallbackInfo ci) {
        if (this.level().isClientSide()) {
            this.mmsGameplay$stance.tick();
        }
    }
}
