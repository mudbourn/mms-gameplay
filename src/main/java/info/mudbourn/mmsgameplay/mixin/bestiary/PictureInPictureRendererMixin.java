package info.mudbourn.mmsgameplay.mixin.bestiary;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import info.mudbourn.mmsgameplay.client.bestiary.ModelView;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.renderer.state.gui.pip.GuiEntityRenderState;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PictureInPictureRenderer.class)
public abstract class PictureInPictureRendererMixin {

    @ModifyExpressionValue(
        method = "blitTexture",
        at = @At(
            value = "CONSTANT",
            args = "intValue=-1"
        )
    )
    private int mmsGameplay$blackOut(int color, PictureInPictureRenderState state, GuiRenderState guiState) {
        return state instanceof GuiEntityRenderState model && Boolean.TRUE.equals(model.renderState().getData(ModelView.SILHOUETTE))
            ? 0xFF000000
            : color;
    }
}
