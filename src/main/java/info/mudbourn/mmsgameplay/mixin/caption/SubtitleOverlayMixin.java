package info.mudbourn.mmsgameplay.mixin.caption;

import info.mudbourn.mmsgameplay.client.caption.CaptionRemap;
import net.minecraft.client.gui.components.SubtitleOverlay;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(SubtitleOverlay.class)
public abstract class SubtitleOverlayMixin {

    @ModifyVariable(
        method = "onPlaySound",
        at = @At("STORE"),
        ordinal = 0
    )
    private Component mmsGameplay$remapBorrowed(Component subtitle, SoundInstance sound, WeighedSoundEvents events, float range) {
        return CaptionRemap.remap(
            subtitle,
            sound
        );
    }
}
