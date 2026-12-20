package info.mudbourn.mmsgameplay.mixin.glider;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import info.mudbourn.mmsgameplay.glider.GliderEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FireworkRocketEntity.class)
public abstract class FireworkRocketEntityMixin extends Entity {

    @Shadow
    private LivingEntity attachedToEntity;

    @Shadow
    private int lifetime;

    protected FireworkRocketEntityMixin(EntityType<?> type, Level level) {
        super(type, level);
    }

    @ModifyExpressionValue(
        method = "tick",
        at = @At(value = "FIELD", target = "Lnet/minecraft/world/phys/Vec3;ZERO:Lnet/minecraft/world/phys/Vec3;", ordinal = 0)
    )
    private Vec3 mmsGameplay$pushGlider(Vec3 original) {
        if (!(this.level() instanceof ServerLevel) || this.attachedToEntity == null || !(this.attachedToEntity.getVehicle() instanceof GliderEntity glider)) {
            return original;
        }

        Vec3 look = glider.getLookAngle();
        Vec3 velocity = glider.getDeltaMovement();
        glider.setDeltaMovement(velocity.add(
            (look.x * 0.1 + (look.x * 1.5 - velocity.x) * 0.5),
            (look.y * 0.1 + (look.y * 1.5 - velocity.y) * 0.5),
            (look.z * 0.1 + (look.z * 1.5 - velocity.z) * 0.5)
        ));

        if (this.tickCount % 2 == 0) {
            glider.damageStack(1);
        }

        this.lifetime--;
        return new Vec3(0, 1.2, 0);
    }
}
