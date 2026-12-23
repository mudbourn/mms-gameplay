package info.mudbourn.mmsgameplay.mixin.storage;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AbstractContainerScreen.class)
public interface ContainerScreenAccessor {

    @Mutable
    @Accessor("imageHeight")
    void mmsGameplay$setImageHeight(int height);
}
