package info.mudbourn.mmsgameplay.mixin.horseman;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.mortuusars.horseman.world.HitchableHorse;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.ItemLike;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Leashable.class)
public interface LeashableMixin {

    @WrapOperation(
        method = "restoreLeashFromSave",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;spawnAtLocation(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/level/ItemLike;)Lnet/minecraft/world/entity/item/ItemEntity;"
        )
    )
    private static ItemEntity mmsGameplay$keepSlotLead(
        Entity entity,
        ServerLevel level,
        ItemLike item,
        Operation<ItemEntity> drop
    ) {
        if (entity instanceof HitchableHorse horse && HitchableHorse.isHitched(horse)) {
            HitchableHorse.setHitched(
                horse,
                false
            );

            return null;
        }

        return drop.call(
            entity,
            level,
            item
        );
    }
}
