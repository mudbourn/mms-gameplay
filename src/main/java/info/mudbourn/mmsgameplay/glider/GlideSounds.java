package info.mudbourn.mmsgameplay.glider;

import info.mudbourn.mmsgameplay.MmsGameplay;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

public final class GlideSounds {

    public static final Holder<SoundEvent> HANG_GLIDER_OPENS = register("item.hang_glider.opens");

    public static final Holder<SoundEvent> WIND = register("generic.wind");

    private GlideSounds() {}

    public static void register() {}

    private static Holder<SoundEvent> register(String path) {
        Identifier id = MmsGameplay.id(path);

        return Registry.registerForHolder(
            BuiltInRegistries.SOUND_EVENT,
            id,
            SoundEvent.createVariableRangeEvent(id)
        );
    }
}
