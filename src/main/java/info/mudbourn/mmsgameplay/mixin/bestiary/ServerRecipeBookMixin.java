package info.mudbourn.mmsgameplay.mixin.bestiary;

import java.util.Collection;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.ServerRecipeBook;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.gamerules.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerRecipeBook.class)
public abstract class ServerRecipeBookMixin {

    @Inject(
        method = "addRecipes",
        at = @At("HEAD"),
        cancellable = true
    )
    private void mmsGameplay$skipUnlocks(
        Collection<RecipeHolder<?>> recipes,
        ServerPlayer player,
        CallbackInfoReturnable<Integer> cir
    ) {
        if (!player.level().getGameRules().get(GameRules.LIMITED_CRAFTING)) cir.setReturnValue(0);
    }
}
