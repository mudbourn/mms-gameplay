package info.mudbourn.mmsgameplay.glider;

import info.mudbourn.mmsgameplay.mixin.glider.ServerGamePacketListenerImplAccessor;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.WindCharge;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public class WindInABottleItem extends Item {

    private final boolean consume;

    public WindInABottleItem(Properties properties, boolean consume) {
        super(properties);

        this.consume = consume;
    }

    public InteractionResult useOnEntityEvent(Player user, Level level, InteractionHand hand, Entity entity, EntityHitResult result) {
        ItemStack stack = user.getItemInHand(hand);

        if (level.isClientSide() || !(entity instanceof WindCharge windCharge) || !stack.is(Items.GLASS_BOTTLE)) {
            return InteractionResult.PASS;
        }

        level.playSound(
            null,
            user.getX(),
            user.getY(),
            user.getZ(),
            SoundEvents.BOTTLE_FILL_DRAGONBREATH,
            SoundSource.NEUTRAL,
            1.0F,
            1.0F
        );

        level.gameEvent(
            user,
            GameEvent.FLUID_PICKUP,
            user.position()
        );

        if (user instanceof ServerPlayer serverPlayer) {
            CriteriaTriggers.PLAYER_INTERACTED_WITH_ENTITY.trigger(
                serverPlayer,
                stack,
                windCharge
            );

            serverPlayer.awardStat(Stats.ITEM_USED.get(this));
        }

        stack.shrink(1);

        user.getInventory().placeItemBackInInventory(
            new ItemStack(this),
            Prediction.SERVER_ONLY
        );

        windCharge.discard();

        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return !this.consume;
    }

    @Override
    public InteractionResult use(Level level, Player user, InteractionHand hand) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }

        ItemStack stack = user.getItemInHand(hand);

        if (user.getRootVehicle() instanceof GliderEntity glider) {
            glider.push(
                Vec3.directionFromRotation(glider.getXRot() - 90.0F, glider.getYRot())
                    .multiply(1.0, 0.6, 1.0)
                    .normalize()
                    .scale(0.8)
            );
        } else {
            user.push(
                user.getLookAngle()
                    .multiply(1.0, 0.5, 1.0)
                    .normalize()
                    .reverse()
                    .scale(0.8)
            );

            user.syncVelocity = true;

            user.checkFallDistanceAccumulation();

            if (user instanceof ServerPlayer player) {
                ((ServerGamePacketListenerImplAccessor) player.connection).setAboveGroundTickCount(0);
            }
        }

        user.getCooldowns().addCooldown(
            stack,
            20
        );

        serverLevel.sendParticles(
            ParticleTypes.GUST_EMITTER_SMALL,
            user.getX(),
            user.getY(),
            user.getZ(),
            0,
            0.0,
            0.0,
            0.0,
            0.0
        );

        serverLevel.playSound(
            null,
            user,
            SoundEvents.WIND_CHARGE_BURST.value(),
            SoundSource.PLAYERS,
            0.5F,
            0.0F
        );

        if (this.consume && !user.isCreative()) {
            stack.shrink(1);

            user.getInventory().placeItemBackInInventory(
                new ItemStack(Items.GLASS_BOTTLE),
                Prediction.SERVER_ONLY
            );
        }

        return InteractionResult.SUCCESS_SERVER;
    }
}
