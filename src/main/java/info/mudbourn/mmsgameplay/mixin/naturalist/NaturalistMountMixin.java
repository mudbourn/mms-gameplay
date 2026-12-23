package info.mudbourn.mmsgameplay.mixin.naturalist;

import com.crispytwig.naturalist.world.entity.animal.elephant.Elephant;
import com.crispytwig.naturalist.world.entity.animal.giraffe.Giraffe;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import info.mudbourn.mmsgameplay.horse.Slope;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({Elephant.class, Giraffe.class})
public abstract class NaturalistMountMixin {

    @WrapOperation(
        method = "travel",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;getYRot()F"
        )
    )
    private float mmsGameplay$faceSlope(LivingEntity rider, Operation<Float> original) {
        return Slope.guide(
            (LivingEntity) (Object) this,
            original.call(rider)
        );
    }
}
