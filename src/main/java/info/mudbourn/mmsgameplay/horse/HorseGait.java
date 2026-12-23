package info.mudbourn.mmsgameplay.horse;

import info.mudbourn.mmsgameplay.MmsGameplay;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.animal.equine.SkeletonHorse;

public final class HorseGait {

    private static final TagKey<EntityType<?>> COASTING = TagKey.create(
        Registries.ENTITY_TYPE,
        MmsGameplay.id("coasting_mounts")
    );

    private static final Identifier MODIFIER = MmsGameplay.id("horse_coasting");

    private static final double COAST_SPEED = 0.115D;

    private static final double LOOSE_SPEED = 0.2D;

    private HorseGait() {}

    public static void update(AbstractHorse horse) {
        AttributeInstance speed = horse.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null) {
            return;
        }

        double amount = pace(horse, speed.getBaseValue()) - speed.getBaseValue();
        if (amount >= 0.0D) {
            speed.removeModifier(MODIFIER);
            return;
        }

        AttributeModifier current = speed.getModifier(MODIFIER);
        if (current != null && current.amount() == amount) {
            return;
        }

        speed.addOrUpdateTransientModifier(new AttributeModifier(
            MODIFIER,
            amount,
            AttributeModifier.Operation.ADD_VALUE
        ));
    }

    private static double pace(AbstractHorse horse, double fullSpeed) {
        if (horse.getControllingPassenger() instanceof ServerPlayer rider) {
            return horse.is(COASTING) && !rider.getLastClientInput().sprint() ? COAST_SPEED : fullSpeed;
        }

        return horse instanceof SkeletonHorse ? LOOSE_SPEED : fullSpeed;
    }
}
