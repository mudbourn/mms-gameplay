package info.mudbourn.mmsgameplay.horse;

import info.mudbourn.mmsgameplay.MmsGameplay;
import info.mudbourn.mmsgameplay.mixin.horse.EntityCollisionInvoker;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class RiderClearance {

    private static final TagKey<EntityType<?>> CLEAR_RIDERS = TagKey.create(
        Registries.ENTITY_TYPE,
        MmsGameplay.id("keeps_riders_clear")
    );

    private static final float SUFFOCATION_WIDTH = 0.8F;

    private static final double SKIN = 1.0E-5D;

    private RiderClearance() {}

    public static Vec3 limit(
        Entity mount,
        Vec3 wanted,
        Vec3 step
    ) {
        if (!mount.isVehicle() || step.lengthSqr() == 0.0D || !mount.is(CLEAR_RIDERS)) {
            return step;
        }

        Vec3 clear = step;
        for (Entity passenger : mount.getPassengers()) {
            if (passenger instanceof Player rider) {
                clear = keepClear(
                    mount,
                    rider,
                    clear
                );
            }
        }

        if (clear.equals(step)) {
            return step;
        }

        boolean climbing = step.y > Math.max(wanted.y, 0.0D);
        if (climbing && clear.y < step.y) {
            clear = clear.with(Direction.Axis.Y, 0.0D);
        }

        return Entity.collideBoundingBox(
            mount,
            clear,
            mount.getBoundingBox(),
            mount.level(),
            List.of()
        );
    }

    private static Vec3 keepClear(
        Entity mount,
        Player rider,
        Vec3 step
    ) {
        AABB body = riderBox(mount, rider);
        List<VoxelShape> blocks = suffocatingBlocks(
            mount,
            body.expandTowards(step)
        );

        AABB core = body.deflate(SKIN);
        for (VoxelShape block : blocks) {
            for (AABB part : block.toAabbs()) {
                if (part.intersects(core)) {
                    return step;
                }
            }
        }

        return EntityCollisionInvoker.mmsGameplay$collideWithShapes(
            step,
            body,
            blocks
        );
    }

    private static AABB riderBox(Entity mount, Player rider) {
        EntityDimensions size = rider.getDimensions(rider.getPose());
        Vec3 seat = mount.getPassengerRidingPosition(rider).subtract(rider.getVehicleAttachmentPoint(mount));

        return EntityDimensions.scalable(
            size.width() * SUFFOCATION_WIDTH,
            size.height()
        ).makeBoundingBox(seat);
    }

    private static List<VoxelShape> suffocatingBlocks(Entity mount, AABB area) {
        Level level = mount.level();
        CollisionContext context = CollisionContext.of(mount);
        List<VoxelShape> blocks = new ArrayList<>();

        for (BlockPos pos : BlockPos.betweenClosed(area)) {
            BlockState state = level.getBlockState(pos);
            if (state.is(BlockTags.LEAVES) || !state.isSuffocating(level, pos)) {
                continue;
            }

            VoxelShape shape = state.getCollisionShape(
                level,
                pos,
                context
            );

            if (!shape.isEmpty()) {
                blocks.add(shape.move(pos));
            }
        }

        return blocks;
    }
}
