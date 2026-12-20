package info.mudbourn.mmsgameplay.glider;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class HangGliderItem extends Item {

    public HangGliderItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player user, InteractionHand hand) {
        ItemStack stack = user.getItemInHand(hand);

        if (level instanceof ServerLevel serverLevel && GliderEntity.create(serverLevel, user, stack, hand)) {
            user.setItemInHand(
                hand,
                ItemStack.EMPTY
            );

            return InteractionResult.SUCCESS_SERVER;
        }

        return super.use(
            level,
            user,
            hand
        );
    }

    public void tickGlider(ServerLevel level, GliderEntity entity, Entity passenger, ItemStack stack) {
        if (entity.tickCount % 2 != 0) {
            return;
        }

        ParticleOptions effect = stack.get(GlideDataComponents.PARTICLE_EFFECT);

        if (effect == null) {
            return;
        }

        level.sendParticles(
            effect,
            entity.getX(),
            entity.getY() + 1.5,
            entity.getZ(),
            Math.max((int) (entity.getDeltaMovement().lengthSqr() * 3.0), 2),
            0.8,
            0.0,
            0.8,
            0.0
        );
    }
}
