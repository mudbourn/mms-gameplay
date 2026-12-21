package info.mudbourn.mmsgameplay.mixin.advancement;

import info.mudbourn.mmsgameplay.advancement.AdvancementGates;
import java.util.Set;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.advancements.AdvancementTree;
import net.minecraft.resources.Identifier;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.advancements.AdvancementVisibilityEvaluator;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerAdvancements.class)
public abstract class PlayerAdvancementsMixin {

    @Shadow
    private AdvancementTree tree;

    @Shadow
    @Final
    private Set<AdvancementNode> rootsToUpdate;

    @Shadow
    public abstract AdvancementProgress getOrStartProgress(AdvancementHolder advancement);

    @Inject(
        method = "markForVisibilityUpdate",
        at = @At("TAIL")
    )
    private void mmsGameplay$updateGatedRows(AdvancementHolder advancement, CallbackInfo ci) {
        for (Identifier row : AdvancementGates.behind(advancement.id())) {
            AdvancementNode node = this.tree.get(row);

            if (node != null) this.rootsToUpdate.add(node.root());
        }
    }

    @ModifyArg(
        method = "updateTreeVisibility",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/server/advancements/AdvancementVisibilityEvaluator;evaluateVisibility(Lnet/minecraft/advancements/AdvancementNode;Ljava/util/function/Predicate;Lnet/minecraft/server/advancements/AdvancementVisibilityEvaluator$Output;)V"
        ),
        index = 2
    )
    private AdvancementVisibilityEvaluator.Output mmsGameplay$hideGatedRows(AdvancementVisibilityEvaluator.Output output) {
        return (node, visible) -> output.accept(
            node,
            visible && AdvancementGates.shows(
                this.tree,
                node,
                step -> this.getOrStartProgress(step.holder()).isDone()
            )
        );
    }
}
