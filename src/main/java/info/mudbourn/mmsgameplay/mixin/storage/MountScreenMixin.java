package info.mudbourn.mmsgameplay.mixin.storage;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import info.mudbourn.mmsgameplay.client.storage.StorageBackground;
import info.mudbourn.mmsgameplay.storage.MountStorage;
import info.mudbourn.mmsgameplay.storage.StorageRows;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.AbstractMountInventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractMountInventoryMenu;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractMountInventoryScreen.class)
public abstract class MountScreenMixin<T extends AbstractMountInventoryMenu> extends AbstractContainerScreen<T> {

    @Shadow
    @Final
    @Mutable
    protected int inventoryColumns;

    @Unique
    private int mmsGameplay$slots;

    private MountScreenMixin(T menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Inject(
        method = "<init>",
        at = @At("TAIL")
    )
    private void mmsGameplay$makeRoom(
        T menu,
        Inventory inventory,
        Component title,
        int columns,
        LivingEntity mount,
        CallbackInfo ci
    ) {
        if (!MountStorage.hasTier(mount)) {
            return;
        }

        int extra = StorageRows.extraHeight(columns);

        this.mmsGameplay$slots = columns;
        this.inventoryColumns = 0;
        this.inventoryLabelY += extra;

        ((ContainerScreenAccessor) this).mmsGameplay$setImageHeight(this.imageHeight + extra);
    }

    @WrapWithCondition(
        method = "extractBackground",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V"
        )
    )
    private boolean mmsGameplay$drawStorage(
        GuiGraphicsExtractor graphics,
        RenderPipeline pipeline,
        Identifier texture,
        int left,
        int top,
        float u,
        float v,
        int width,
        int height,
        int textureWidth,
        int textureHeight
    ) {
        if (this.mmsGameplay$slots == 0) {
            return true;
        }

        StorageBackground.draw(
            graphics,
            left,
            top,
            this.mmsGameplay$slots
        );

        return false;
    }
}
