package info.mudbourn.mmsgameplay.mixin.advancement;

import info.mudbourn.mmsgameplay.advancement.KindCounts;
import net.minecraft.advancements.triggers.BredAnimalsTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.animal.Animal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BredAnimalsTrigger.class)
public abstract class BredAnimalsTriggerMixin {

    @Inject(
        method = "trigger",
        at = @At("HEAD")
    )
    private void mmsGameplay$countKind(
        ServerPlayer player,
        Animal parent,
        Animal partner,
        AgeableMob child,
        CallbackInfo ci
    ) {
        KindCounts.bred(
            player,
            child == null ? parent.getType() : child.getType()
        );
    }
}
