package info.mudbourn.mmsgameplay.mixin.horse;

import info.mudbourn.mmsgameplay.horse.HorseFoliage;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(LeavesBlock.class)
public abstract class LeavesBlockMixin extends Block {

    private LeavesBlockMixin(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getCollisionShape(
        BlockState state,
        BlockGetter level,
        BlockPos pos,
        CollisionContext context
    ) {
        if (HorseFoliage.isRidden(context)) {
            return HorseFoliage.leavesShape(
                state,
                pos,
                state.getShape(level, pos),
                context
            );
        }

        return super.getCollisionShape(
            state,
            level,
            pos,
            context
        );
    }
}
