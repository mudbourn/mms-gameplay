package info.mudbourn.mmsgameplay.thermal;

import com.github.thedeathlycow.thermoo.api.core.v2.TemperatureAware;
import com.github.thedeathlycow.thermoo.api.core.v2.TemperatureRecord;
import com.github.thedeathlycow.thermoo.api.core.v2.TemperatureUnit;
import com.github.thedeathlycow.thermoo.api.core.v2.event.EnvironmentTickContext;
import com.github.thedeathlycow.thermoo.api.core.v2.event.LivingEntityTemperatureTickEvents;
import com.github.thedeathlycow.thermoo.api.core.v2.source.TemperatureSources;
import com.github.thedeathlycow.thermoo.api.entity.v1.ThermooAttributes;
import com.github.thedeathlycow.thermoo.api.environment.v2.EnvironmentLookup;
import com.github.thedeathlycow.thermoo.api.environment.v2.component.EnvironmentComponentTypes;
import info.mudbourn.mmsgameplay.MmsGameplay;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;

public final class ThermalProfiles {

    // OPEN profile tags
    private static final TagKey<EntityType<?>> FROST_NATIVE = tag("frost_native");
    private static final TagKey<EntityType<?>> COLD_HARDY = tag("cold_hardy");
    private static final TagKey<EntityType<?>> WARM_HARDY = tag("warm_hardy");
    private static final TagKey<EntityType<?>> HEAT_NATIVE = tag("heat_native");
    private static final TagKey<EntityType<?>> HEAT_FRAGILE = tag("heat_fragile");
    private static final TagKey<EntityType<?>> COLD_FRAGILE = tag("cold_fragile");
    // END profile tags

    private static final double MOB_TEMPERATURE_RANGE = 45.0D;

    private static final double COLD_BELOW_C = 5.0D;

    private static final double HOT_ABOVE_C = 30.0D;

    private static final double DEGREES_PER_POINT = 5.0D;

    private static final float AREA_CAP = 0.75F;

    private static final int AREA_INTERVAL = 20;

    private static final double PLAYER_RANGE = 64.0D;

    private ThermalProfiles() {}

    public static void register() {
        // OPEN attribute bases
        range(ThermooAttributes.MIN_TEMPERATURE);
        range(ThermooAttributes.MAX_TEMPERATURE);
        resistance(ThermooAttributes.ENVIRONMENT_FROST_RESISTANCE, COLD_HARDY, 1.0D, null, 0.0D);
        resistance(ThermooAttributes.ENVIRONMENT_HEAT_RESISTANCE, WARM_HARDY, 1.0D, null, 0.0D);
        resistance(ThermooAttributes.FROST_RESISTANCE, COLD_HARDY, 0.25D, COLD_FRAGILE, -0.5D);
        resistance(ThermooAttributes.HEAT_RESISTANCE, WARM_HARDY, 0.25D, HEAT_FRAGILE, -0.5D);
        // END attribute bases

        // OPEN Thermoo refuses mods on the environment source and gives mobs no area lookup, so the passive tick does it
        LivingEntityTemperatureTickEvents.getTemperatureChange(TemperatureSources.PASSIVE)
            .register(ThermalProfiles::areaChange);
        // END
    }

    // OPEN area tick
    private static int areaChange(EnvironmentTickContext<? extends LivingEntity> context) {
        LivingEntity entity = context.affected();
        if (entity instanceof Player || (entity.tickCount + entity.getId()) % AREA_INTERVAL != 0) {
            return 0;
        }
        if (context.level().getNearestPlayer(entity, PLAYER_RANGE) == null) {
            return 0;
        }

        TemperatureRecord record = EnvironmentLookup.getInstance()
            .findEnvironmentComponents(context.level(), context.pos())
            .get(EnvironmentComponentTypes.TEMPERATURE);
        if (record == null) {
            return 0;
        }

        double celsius = record.valueInUnit(TemperatureUnit.CELSIUS);
        TemperatureAware aware = TemperatureAware.get(entity);
        float scale = aware.thermoo$getTemperatureScale();

        if (celsius < COLD_BELOW_C) {
            if (!aware.thermoo$canFreeze() || scale <= -AREA_CAP) {
                return 0;
            }
            double push = Math.ceil((COLD_BELOW_C - celsius) / DEGREES_PER_POINT);
            return -(int) Math.round(push * open(aware.thermoo$getEnvironmentColdResistance()));
        }

        if (celsius > HOT_ABOVE_C) {
            if (!aware.thermoo$canOverheat() || scale >= AREA_CAP) {
                return 0;
            }
            double push = Math.ceil((celsius - HOT_ABOVE_C) / DEGREES_PER_POINT);
            return (int) Math.round(push * open(aware.thermoo$getEnvironmentHeatResistance()));
        }

        int temperature = aware.thermoo$getTemperature();
        return Integer.compare(0, temperature);
    }
    // END area tick

    private static double open(double resistance) {
        return Math.clamp(1.0D - resistance, 0.0D, 2.0D);
    }

    private static void range(Holder<Attribute> attribute) {
        ThermooAttributes.baseValueEvent(attribute).register((entity, base) ->
            entity instanceof Player || base > 0.0D ? base : MOB_TEMPERATURE_RANGE
        );
    }

    private static void resistance(
        Holder<Attribute> attribute,
        TagKey<EntityType<?>> hardy,
        double hardyValue,
        TagKey<EntityType<?>> fragile,
        double fragileValue
    ) {
        ThermooAttributes.baseValueEvent(attribute).register((entity, base) -> {
            if (entity instanceof Player) {
                return base;
            }
            if (entity.getType().builtInRegistryHolder().is(hardy)) {
                return base + hardyValue;
            }
            if (fragile != null && entity.getType().builtInRegistryHolder().is(fragile)) {
                return base + fragileValue;
            }
            return base;
        });
    }

    private static TagKey<EntityType<?>> tag(String name) {
        return TagKey.create(Registries.ENTITY_TYPE, MmsGameplay.id("thermal/" + name));
    }
}
