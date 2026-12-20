package info.mudbourn.mmsgameplay.glider;

import info.mudbourn.mmsgameplay.MmsGameplay;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.stats.StatFormatter;
import net.minecraft.stats.Stats;

public final class GlideStats {

    public static final Identifier GLIDE_ONE_CM = MmsGameplay.id("glide_one_cm");

    private GlideStats() {}

    public static void register() {
        Registry.register(BuiltInRegistries.TRIGGER_TYPES, MmsGameplay.id("fly_with_glider"), GliderEntity.FLY_WITH_GLIDER);
        Registry.register(
            BuiltInRegistries.CUSTOM_STAT,
            GLIDE_ONE_CM,
            GLIDE_ONE_CM
        );

        Stats.CUSTOM.get(
            GLIDE_ONE_CM,
            StatFormatter.DISTANCE
        );
    }
}
