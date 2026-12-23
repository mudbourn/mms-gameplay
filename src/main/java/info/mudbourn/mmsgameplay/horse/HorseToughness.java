package info.mudbourn.mmsgameplay.horse;

import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.animal.equine.Donkey;
import net.minecraft.world.entity.animal.equine.ZombieHorse;

public final class HorseToughness {

    private static final float FIRE_WEAKNESS = 2.0F;

    private static final float FALL_TOUGHNESS = 0.5F;

    private HorseToughness() {}

    public static float scaleDamage(AbstractHorse horse, DamageSource source, float damage) {
        boolean undead = horse instanceof ZombieHorse;
        if (undead && source.is(DamageTypeTags.IS_FIRE)) {
            return damage * FIRE_WEAKNESS;
        }

        boolean sureFooted = undead || horse instanceof Donkey;

        return sureFooted && source.is(DamageTypeTags.IS_FALL) ? damage * FALL_TOUGHNESS : damage;
    }
}
