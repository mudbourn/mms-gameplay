package info.mudbourn.mmsgameplay.client.glider;

import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;

public class GliderRenderState extends EntityRenderState {

    public final ItemStackRenderState item = new ItemStackRenderState();

    public float yRot;

    public float xRot;

    public float roll;
}
