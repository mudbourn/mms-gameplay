package info.mudbourn.mmsgameplay.mixin.horse;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import info.mudbourn.mmsgameplay.horse.RiderClearance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Entity.class)
public abstract class EntityMountMixin {

    @WrapOperation(
        method = "move",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;collide(Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/Vec3;"
        )
    )
    private Vec3 mmsGameplay$keepRidersClear(
        Entity mount,
        Vec3 wanted,
        Operation<Vec3> collide
    ) {
        return RiderClearance.limit(
            mount,
            wanted,
            collide.call(
                mount,
                wanted
            )
        );
    }
}
