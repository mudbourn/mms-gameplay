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

public final class HorseGait {

    private static final TagKey<EntityType<?>> COASTING = TagKey.create(
        Registries.ENTITY_TYPE,
        MmsGameplay.id("coasting_mounts")
    );

    private static final Identifier MODIFIER = MmsGameplay.id("horse_coasting");

    private static final double COAST_SPEED = 0.115D;

    private HorseGait() {}

    public static void update(AbstractHorse horse) {
        AttributeInstance speed = horse.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null) {
            return;
        }

        double amount = COAST_SPEED - speed.getBaseValue();
        if (amount >= 0.0D || !isCoasting(horse)) {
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

    private static boolean isCoasting(AbstractHorse horse) {
        return horse.is(COASTING)
            && horse.getControllingPassenger() instanceof ServerPlayer rider
            && !rider.getLastClientInput().sprint();
    }
}
