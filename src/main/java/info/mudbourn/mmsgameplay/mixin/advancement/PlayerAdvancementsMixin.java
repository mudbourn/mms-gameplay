package info.mudbourn.mmsgameplay.mixin.advancement;

import info.mudbourn.mmsgameplay.advancement.AdvancementReveal;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.advancements.AdvancementVisibilityEvaluator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(PlayerAdvancements.class)
public abstract class PlayerAdvancementsMixin {

    @Shadow
    public abstract AdvancementProgress getOrStartProgress(AdvancementHolder advancement);

    @ModifyArg(
        method = "updateTreeVisibility",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/server/advancements/AdvancementVisibilityEvaluator;evaluateVisibility(Lnet/minecraft/advancements/AdvancementNode;Ljava/util/function/Predicate;Lnet/minecraft/server/advancements/AdvancementVisibilityEvaluator$Output;)V"
        ),
        index = 2
    )
    private AdvancementVisibilityEvaluator.Output mmsGameplay$revealOneStep(AdvancementVisibilityEvaluator.Output output) {
        return (node, visible) -> output.accept(
            node,
            visible && AdvancementReveal.shows(
                node,
                step -> this.getOrStartProgress(step.holder()).isDone()
            )
        );
    }
}
