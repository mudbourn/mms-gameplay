package info.mudbourn.mmsgameplay.mixin.advancement;

import info.mudbourn.mmsgameplay.advancement.BestiaryMilestones;
import info.mudbourn.mmsgameplay.advancement.KindCounts;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class PlayerKillMixin {

    @Inject(
        method = "killedEntity",
        at = @At("RETURN")
    )
    private void mmsGameplay$countKind(
        ServerLevel level,
        LivingEntity killed,
        DamageSource source,
        CallbackInfoReturnable<Boolean> cir
    ) {
        if (!((Object) this instanceof ServerPlayer player)) return;

        KindCounts.killed(
            player,
            killed.getType()
        );

        BestiaryMilestones.check(player);
    }
}
