package info.mudbourn.mmsgameplay.mixin.horse;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import info.mudbourn.mmsgameplay.horse.UndeadHorses;
import info.mudbourn.mmsgameplay.horse.UndeadTaming;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.animal.equine.SkeletonHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SkeletonHorse.class)
public abstract class SkeletonHorseMixin extends AbstractHorse {

    private SkeletonHorseMixin(EntityType<? extends AbstractHorse> type, Level level) {
        super(type, level);
    }

    @ModifyReturnValue(
        method = "createAttributes",
        at = @At("RETURN")
    )
    private static AttributeSupplier.Builder mmsGameplay$tuneAttributes(AttributeSupplier.Builder attributes) {
        return attributes
            .add(Attributes.MAX_HEALTH, UndeadHorses.SKELETON_HEALTH)
            .add(Attributes.MOVEMENT_SPEED, UndeadHorses.SKELETON_SPEED);
    }

    // Floating //
        @Override
        public void tick() {
            super.tick();

            UndeadHorses.buoy(this);
        }

        @Override
        public boolean canStandOnFluid(FluidState fluid) {
            return fluid.is(FluidTags.WATER);
        }

        @Override
        public VoxelShape getLiquidCollisionShape() {
            return UndeadHorses.FLOAT_SHAPE;
        }

        @Override
        protected void checkFallDamage(
            double drop,
            boolean onGround,
            BlockState state,
            BlockPos pos
        ) {
            if (UndeadHorses.isAfloat(this)) {
                this.resetFallDistance();
                return;
            }

            super.checkFallDamage(
                drop,
                onGround,
                state,
                pos
            );
        }
    // END Floating //

    @Inject(
        method = "mobInteract",
        at = @At("HEAD"),
        cancellable = true
    )
    private void mmsGameplay$eatBoneMeal(
        Player player,
        InteractionHand hand,
        CallbackInfoReturnable<InteractionResult> cir
    ) {
        SkeletonHorse horse = (SkeletonHorse) (Object) this;
        ItemStack stack = player.getItemInHand(hand);
        if (stack.is(Items.BONE_MEAL) && !horse.isTrap() && UndeadTaming.wantsTreat(horse)) {
            cir.setReturnValue(UndeadTaming.feed(
                horse,
                player,
                stack,
                SoundEvents.HORSE_EAT
            ));
        }
    }
}
