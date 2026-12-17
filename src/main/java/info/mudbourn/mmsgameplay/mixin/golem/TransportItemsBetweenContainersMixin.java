package info.mudbourn.mmsgameplay.mixin.golem;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import info.mudbourn.mmsgameplay.golem.GolemSorting;
import info.mudbourn.mmsgameplay.golem.LastItemHolder;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.TransportItemsBetweenContainers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(TransportItemsBetweenContainers.class)
public abstract class TransportItemsBetweenContainersMixin {

    private static final int MMS_HELD_STACK = 16;

    @Shadow
    private TransportItemsBetweenContainers.TransportItemTarget target;

    @Shadow
    private static boolean isPickingUpItems(PathfinderMob body) {
        throw new AssertionError();
    }

    @Shadow
    private static boolean matchesGettingItemsRequirement(Container container) {
        throw new AssertionError();
    }

    @Shadow
    private static boolean matchesLeavingItemsRequirement(
        PathfinderMob body,
        Container container
    ) {
        throw new AssertionError();
    }

    @Shadow
    protected abstract void clearMemoriesAfterMatchingTargetFound(PathfinderMob body);

    @Shadow
    protected abstract void stopTargetingCurrentTarget(PathfinderMob body);

    @Shadow
    protected abstract void setVisitedBlockPos(
        PathfinderMob body,
        Level level,
        BlockPos pos
    );

    @ModifyExpressionValue(
        method = "onReachedTarget",
        at = @At(
            value = "CONSTANT",
            args = "intValue=60"
        )
    )
    private int mmsGameplay$interactionTime(int original) {
        return 30;
    }

    @ModifyExpressionValue(
        method = "enterCooldownAfterNoMatchingTargetFound",
        at = @At(
            value = "CONSTANT",
            args = "intValue=140"
        )
    )
    private int mmsGameplay$cooldown(int original) {
        return 70;
    }

    @ModifyExpressionValue(
        method = "setVisitedBlockPos",
        at = @At(
            value = "CONSTANT",
            args = "intValue=10"
        )
    )
    private int mmsGameplay$chestsRemembered(int original) {
        return 25;
    }

    @ModifyArg(
        method = "onReachedTarget",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/ai/behavior/TransportItemsBetweenContainers;doReachedTargetInteraction(Lnet/minecraft/world/entity/PathfinderMob;Lnet/minecraft/world/Container;Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)V"
        ),
        index = 2
    )
    private BiConsumer<PathfinderMob, Container> mmsGameplay$pickUpCallback(BiConsumer<PathfinderMob, Container> original) {
        return this::mmsGameplay$pickUpItems;
    }

    @ModifyArg(
        method = "onReachedTarget",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/ai/behavior/TransportItemsBetweenContainers;doReachedTargetInteraction(Lnet/minecraft/world/entity/PathfinderMob;Lnet/minecraft/world/Container;Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)V"
        ),
        index = 4
    )
    private BiConsumer<PathfinderMob, Container> mmsGameplay$putDownCallback(BiConsumer<PathfinderMob, Container> original) {
        return this::mmsGameplay$putDownItem;
    }

    @WrapOperation(
        method = "updateInvalidTarget",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/ai/behavior/TransportItemsBetweenContainers;setVisitedBlockPos(Lnet/minecraft/world/entity/PathfinderMob;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)V"
        )
    )
    private void mmsGameplay$markVisitedOnMismatch(
        TransportItemsBetweenContainers task,
        PathfinderMob body,
        Level level,
        BlockPos pos,
        Operation<Void> original
    ) {
        Container container = this.target.container();
        boolean mismatch = isPickingUpItems(body)
            ? !matchesGettingItemsRequirement(container)
            : !matchesLeavingItemsRequirement(
                body,
                container
            );
        if (mismatch) {
            original.call(
                task,
                body,
                level,
                pos
            );
        }
    }

    @WrapOperation(
        method = "matchesLeavingItemsRequirement",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/ai/behavior/TransportItemsBetweenContainers;hasItemMatchingHandItem(Lnet/minecraft/world/entity/PathfinderMob;Lnet/minecraft/world/Container;)Z"
        )
    )
    private static boolean mmsGameplay$sortedMatch(
        PathfinderMob body,
        Container container,
        Operation<Boolean> original
    ) {
        return GolemSorting.hasMatch(
            body.getMainHandItem(),
            container
        );
    }

    private void mmsGameplay$pickUpItems(
        PathfinderMob body,
        Container container
    ) {
        ItemStack picked = mmsGameplay$takeFromContainer(
            body,
            container
        );

        body.setItemSlot(
            EquipmentSlot.MAINHAND,
            picked
        );
        body.setGuaranteedDrop(EquipmentSlot.MAINHAND);
        container.setChanged();

        ItemStack last = mmsGameplay$lastItem(body);
        if (last.isEmpty() || !ItemStack.isSameItem(
            last,
            picked
        )) {
            this.clearMemoriesAfterMatchingTargetFound(body);
        }
    }

    private void mmsGameplay$putDownItem(
        PathfinderMob body,
        Container container
    ) {
        ItemStack left = mmsGameplay$addToContainer(
            body,
            container
        );

        container.setChanged();
        body.setItemSlot(
            EquipmentSlot.MAINHAND,
            left
        );
        if (left.isEmpty()) {
            if (!(body instanceof LastItemHolder)) {
                this.clearMemoriesAfterMatchingTargetFound(body);
            }
        } else {
            this.stopTargetingCurrentTarget(body);
            if (container instanceof BaseContainerBlockEntity blockEntity) {
                this.setVisitedBlockPos(
                    body,
                    body.level(),
                    blockEntity.getBlockPos()
                );
            }
        }
    }

    private static ItemStack mmsGameplay$takeFromContainer(
        PathfinderMob body,
        Container container
    ) {
        ItemStack last = mmsGameplay$lastItem(body);
        int firstSlot = -1;
        int firstAmount = 0;
        int slot = 0;

        for (ItemStack stack : container) {
            if (!stack.isEmpty() && firstSlot < 0) {
                firstSlot = slot;
                firstAmount = Math.min(
                    stack.getCount(),
                    MMS_HELD_STACK
                );
            }

            if (!last.isEmpty() && ItemStack.isSameItem(
                last,
                stack
            )) {
                return container.removeItem(
                    slot,
                    Math.min(
                        stack.getCount(),
                        MMS_HELD_STACK
                    )
                );
            }
            slot++;
        }
        return firstSlot < 0 ? ItemStack.EMPTY : container.removeItem(
            firstSlot,
            firstAmount
        );
    }

    private static ItemStack mmsGameplay$addToContainer(
        PathfinderMob body,
        Container container
    ) {
        ItemStack hand = body.getMainHandItem();
        ItemStack handCopy = hand.copy();
        int slot = 0;

        for (ItemStack stack : container) {
            if (stack.isEmpty()) {
                container.setItem(
                    slot,
                    hand
                );
                mmsGameplay$remember(
                    body,
                    handCopy
                );
                return ItemStack.EMPTY;
            }

            if (ItemStack.isSameItemSameComponents(
                stack,
                hand
            ) && stack.getCount() < stack.getMaxStackSize()) {
                int toInsert = Math.min(
                    stack.getMaxStackSize() - stack.getCount(),
                    hand.getCount()
                );

                stack.grow(toInsert);
                hand.shrink(toInsert);
                container.setItem(
                    slot,
                    stack
                );
                if (hand.isEmpty()) {
                    mmsGameplay$remember(
                        body,
                        handCopy
                    );
                    return ItemStack.EMPTY;
                }
            }
            slot++;
        }
        return hand;
    }

    private static ItemStack mmsGameplay$lastItem(PathfinderMob body) {
        return body instanceof LastItemHolder holder ? holder.mmsGameplay$getLastItemStack() : ItemStack.EMPTY;
    }

    private static void mmsGameplay$remember(
        PathfinderMob body,
        ItemStack stack
    ) {
        if (body instanceof LastItemHolder holder) {
            holder.mmsGameplay$setLastItemStack(stack);
        }
    }
}
