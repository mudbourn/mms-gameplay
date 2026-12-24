package info.mudbourn.mmsgameplay.mixin.horse;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

@Pseudo
@Mixin(targets = "com.github.alexmodguy.alexscaves.server.entity.living.AtlatitanEntity")
public abstract class AtlatitanMixin {

    @Unique
    private static final float STEP = 4.0F;

    public float maxUpStep() {
        return STEP;
    }
}
