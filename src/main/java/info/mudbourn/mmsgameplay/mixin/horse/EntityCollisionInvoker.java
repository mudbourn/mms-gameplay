package info.mudbourn.mmsgameplay.mixin.horse;

import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Entity.class)
public interface EntityCollisionInvoker {

    @Invoker("collideWithShapes")
    static Vec3 mmsGameplay$collideWithShapes(
        Vec3 movement,
        AABB box,
        List<VoxelShape> shapes
    ) {
        throw new AssertionError();
    }
}
