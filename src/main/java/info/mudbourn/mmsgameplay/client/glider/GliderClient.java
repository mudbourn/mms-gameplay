package info.mudbourn.mmsgameplay.client.glider;

import info.mudbourn.mmsgameplay.glider.GlideEntities;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public final class GliderClient {

    private GliderClient() {}

    public static void register() {
        EntityRendererRegistry.register(
            GlideEntities.GLIDER,
            GliderRenderer::new
        );
    }
}
