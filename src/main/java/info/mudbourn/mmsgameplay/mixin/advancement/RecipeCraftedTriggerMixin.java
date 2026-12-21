package info.mudbourn.mmsgameplay.mixin.advancement;

import info.mudbourn.mmsgameplay.advancement.KindCounts;
import java.util.List;
import net.minecraft.advancements.triggers.RecipeCraftedTrigger;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.SmithingTrimRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RecipeCraftedTrigger.class)
public abstract class RecipeCraftedTriggerMixin {

    @Inject(
        method = "trigger",
        at = @At("HEAD")
    )
    private void mmsGameplay$countTrim(
        ServerPlayer player,
        ResourceKey<Recipe<?>> recipe,
        List<ItemStack> ingredients,
        CallbackInfo ci
    ) {
        player.level()
            .getServer()
            .getRecipeManager()
            .byKey(recipe)
            .filter(holder -> holder.value() instanceof SmithingTrimRecipe)
            .ifPresent(holder -> KindCounts.trimmed(player));
    }
}
