package info.mudbourn.mmsgameplay.horse;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityEvent;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class UndeadTaming {

    private static final int TAME_ODDS = 3;

    private static final float HEALING = 4.0F;

    private UndeadTaming() {}

    public static boolean wantsTreat(AbstractHorse horse) {
        return !horse.isVehicle() && (!isOwned(horse) || horse.getHealth() < horse.getMaxHealth());
    }

    private static boolean isOwned(AbstractHorse horse) {
        return horse.isTamed() && horse.getOwnerReference() != null;
    }

    public static InteractionResult feed(
        AbstractHorse horse,
        Player player,
        ItemStack treat,
        SoundEvent sound
    ) {
        if (!(horse.level() instanceof ServerLevel level)) {
            return InteractionResult.SUCCESS;
        }

        treat.consume(1, player);
        horse.setPersistenceRequired();
        horse.playSound(sound);

        if (isOwned(horse)) {
            horse.heal(HEALING);
        } else if (horse.isTamed() || horse.getRandom().nextInt(TAME_ODDS) == 0) {
            horse.tameWithName(player);
        } else {
            level.broadcastEntityEvent(horse, EntityEvent.TAMING_FAILED);
        }

        return InteractionResult.SUCCESS_SERVER;
    }
}
