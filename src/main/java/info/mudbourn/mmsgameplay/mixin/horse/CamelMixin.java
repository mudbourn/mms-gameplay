package info.mudbourn.mmsgameplay.mixin.horse;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Camel.class)
public abstract class CamelMixin extends AbstractHorse {

    private CamelMixin(EntityType<? extends AbstractHorse> type, Level level) {
        super(type, level);
    }

    @ModifyReturnValue(
        method = "getRiddenSpeed",
        at = @At("RETURN")
    )
    private float mmsGameplay$keepPace(float speed) {
        return (float) this.getAttributeValue(Attributes.MOVEMENT_SPEED);
    }

    @ModifyExpressionValue(
        method = "executeRidersJump",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/animal/camel/Camel;getAttributeValue(Lnet/minecraft/core/Holder;)D"
        )
    )
    private double mmsGameplay$dashEvenly(double speed) {
        return this.getAttributeBaseValue(Attributes.MOVEMENT_SPEED);
    }
}
