package info.mudbourn.mmsgameplay.horse;

import info.mudbourn.mmsgameplay.MmsGameplay;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public final class SecondSeat {

    private static final TagKey<EntityType<?>> TWO_RIDERS = TagKey.create(
        Registries.ENTITY_TYPE,
        MmsGameplay.id("two_rider_mounts")
    );

    private static final double FRONT = 0.25D;

    private static final double BACK = -0.45D;

    private SecondSeat() {}

    public static boolean isFree(AbstractHorse horse, Entity passenger) {
        return passenger instanceof Player
            && horse.getPassengers().size() == 1
            && horse.is(TWO_RIDERS)
            && horse.getControllingPassenger() instanceof Player driver
            && driver != passenger;
    }

    public static boolean isInBack(Player player) {
        return player.getVehicle() instanceof AbstractHorse horse
            && horse.is(TWO_RIDERS)
            && horse.getPassengers().indexOf(player) == 1;
    }

    public static Vec3 offset(
        AbstractHorse horse,
        Entity passenger,
        float scale
    ) {
        if (horse.getPassengers().size() < 2 || !horse.is(TWO_RIDERS)) {
            return Vec3.ZERO;
        }

        double along = horse.getPassengers().indexOf(passenger) == 0 ? FRONT : BACK;

        return new Vec3(
            0.0D,
            0.0D,
            along * scale
        ).yRot(-horse.getYRot() * Mth.DEG_TO_RAD);
    }
}
