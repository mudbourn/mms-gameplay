package info.mudbourn.mmsgameplay.horse;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class HorseFoliage {

    private static final int MAX_BUSH_TRUNK = 3;

    private HorseFoliage() {}

    public static boolean isRidden(CollisionContext context) {
        return context instanceof EntityCollisionContext entityContext
            && entityContext.getEntity() instanceof AbstractHorse horse
            && horse.getControllingPassenger() instanceof Player;
    }

    public static VoxelShape leavesShape(
        BlockState state,
        BlockPos pos,
        VoxelShape shape,
        CollisionContext context
    ) {
        return isRiddenInto(shape, pos, context) && isNaturalLeaves(state) ? Shapes.empty() : shape;
    }

    public static VoxelShape trunkShape(
        BlockState state,
        BlockGetter level,
        BlockPos pos,
        VoxelShape shape,
        CollisionContext context
    ) {
        return isRiddenInto(shape, pos, context)
            && state.is(BlockTags.LOGS)
            && isBushTrunk(level, pos) ? Shapes.empty() : shape;
    }

    private static boolean isRiddenInto(
        VoxelShape shape,
        BlockPos pos,
        CollisionContext context
    ) {
        return isRidden(context) && !context.isAbove(shape, pos, false);
    }

    private static boolean isNaturalLeaves(BlockState state) {
        return state.getBlock() instanceof LeavesBlock && !state.getValue(LeavesBlock.PERSISTENT);
    }

    private static boolean isBushTrunk(BlockGetter level, BlockPos pos) {
        BlockPos.MutableBlockPos cursor = pos.mutable();
        int height = 1;

        while (level.getBlockState(cursor.move(Direction.DOWN)).is(BlockTags.LOGS)) {
            if (++height > MAX_BUSH_TRUNK) {
                return false;
            }
        }

        cursor.set(pos);
        while (level.getBlockState(cursor.move(Direction.UP)).is(BlockTags.LOGS)) {
            if (++height > MAX_BUSH_TRUNK) {
                return false;
            }
        }

        return isNaturalLeaves(level.getBlockState(cursor));
    }
}
