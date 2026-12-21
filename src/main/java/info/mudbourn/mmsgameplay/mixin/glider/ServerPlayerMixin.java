package info.mudbourn.mmsgameplay.mixin.glider;

import com.llamalad7.mixinextras.sugar.Local;
import info.mudbourn.mmsgameplay.advancement.ToolAdvancements;
import info.mudbourn.mmsgameplay.glider.GliderEntity;
import info.mudbourn.mmsgameplay.glider.GlideStats;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {

    @Unique
    private static final int MMS_GLIDE_GOAL_CM = 100000;

    @Inject(
        method = "checkRidingStatistics",
        at = @At(
            value = "INVOKE_ASSIGN",
            target = "Lnet/minecraft/server/level/ServerPlayer;getVehicle()Lnet/minecraft/world/entity/Entity;",
            shift = At.Shift.AFTER
        )
    )
    private void mmsGameplay$countGlideDistance(
        double dx,
        double dy,
        double dz,
        CallbackInfo ci,
        @Local Entity vehicle,
        @Local int distance
    ) {
        if (!(vehicle instanceof GliderEntity)) return;

        ServerPlayer player = (ServerPlayer) (Object) this;

        player.awardStat(
            GlideStats.GLIDE_ONE_CM,
            distance
        );

        if (player.getStats().getValue(Stats.CUSTOM.get(GlideStats.GLIDE_ONE_CM)) >= MMS_GLIDE_GOAL_CM) {
            ToolAdvancements.GLIDE_1KM.grant(player);
        }
    }
}
