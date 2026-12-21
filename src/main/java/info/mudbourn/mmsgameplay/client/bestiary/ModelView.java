package info.mudbourn.mmsgameplay.client.bestiary;

import info.mudbourn.mmsgameplay.MmsGameplay;
import info.mudbourn.mmsgameplay.bestiary.MobEntry;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ModelView extends AbstractWidget {

    public static final RenderStateDataKey<Boolean> SILHOUETTE = RenderStateDataKey.create(
        () -> MmsGameplay.MOD_ID + ":silhouette"
    );

    static final int BACKGROUND = 0xA0000000;

    private static final Logger LOGGER = LoggerFactory.getLogger(ModelView.class);
    private static final int BORDER = 0xFF555555;
    private static final float FILL = 0.7F;
    private static final float DEFAULT_YAW = -0.5F;
    private static final float DEFAULT_PITCH = -0.15F;
    private static final float TURN_PER_PIXEL = 0.02F;
    private static final float MAX_PITCH = 1.3F;
    private static final int FIRST_ID = -1_000_000;

    private static int lastId = FIRST_ID;
    private Entity entity;
    private boolean silhouette;
    private float yaw = DEFAULT_YAW;
    private float pitch = DEFAULT_PITCH;
    private float zoom = 1.0F;

    ModelView(int x, int y, int width, int height) {
        super(
            x,
            y,
            width,
            height,
            Component.empty()
        );
    }

    void show(MobEntry entry) {
        silhouette = entry != null && ClientBestiary.stage(entry) == Stage.UNKNOWN;

        if (entry != null && entity != null && entity.getType() == entry.type()) return;

        entity = entry == null ? null : create(entry);
        yaw = DEFAULT_YAW;
        pitch = DEFAULT_PITCH;
        zoom = 1.0F;
    }

    void tick() {
        if (entity != null) entity.tickCount++;
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(
            getX(),
            getY(),
            getRight(),
            getBottom(),
            BACKGROUND
        );

        graphics.outline(
            getX(),
            getY(),
            width,
            height,
            BORDER
        );

        EntityRenderState state = entity == null ? null : state(partialTick);

        if (state == null) {
            graphics.centeredText(
                Minecraft.getInstance().font,
                Names.text("no_model"),
                getX() + width / 2,
                getY() + height / 2 - 4,
                Stage.UNKNOWN.color()
            );

            return;
        }

        Quaternionf turn = new Quaternionf()
            .rotateX(pitch)
            .rotateY(yaw);
        float scale = zoom * FILL * Math.min(
            width / Math.max(
                state.boundingBoxWidth,
                0.4F
            ),
            height / Math.max(
                state.boundingBoxHeight,
                0.4F
            )
        );

        graphics.entity(
            state,
            scale,
            new Vector3f(
                0.0F,
                state.boundingBoxHeight / 2.0F,
                0.0F
            ),
            new Quaternionf()
                .rotateZ(Mth.PI)
                .mul(turn),
            turn,
            getX() + 1,
            getY() + 1,
            getRight() - 1,
            getBottom() - 1
        );
    }

    @Override
    protected void onDrag(MouseButtonEvent event, double dragX, double dragY) {
        yaw += (float) dragX * TURN_PER_PIXEL;
        pitch = Mth.clamp(
            pitch - (float) dragY * TURN_PER_PIXEL,
            -MAX_PITCH,
            MAX_PITCH
        );
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        zoom = Mth.clamp(
            zoom * (float) Math.pow(
                1.15,
                scrollY
            ),
            0.4F,
            4.0F
        );

        return true;
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {}

    private static Entity create(MobEntry entry) {
        Minecraft minecraft = Minecraft.getInstance();

        try {
            Entity entity = entry
                .type()
                .create(
                    minecraft.level,
                    EntitySpawnReason.LOAD
                );

            if (entity == null) return null;

            entity.setId(--lastId);

            entity.setPos(minecraft.player.position());

            return entity;
        } catch (RuntimeException error) {
            LOGGER.warn(
                "Could not create {} for the bestiary",
                EntityType.getKey(entry.type()),
                error
            );

            return null;
        }
    }

    private EntityRenderState state(float partialTick) {
        try {
            EntityRenderState state = Minecraft
                .getInstance()
                .getEntityRenderDispatcher()
                .getRenderer(entity)
                .createRenderState(
                    entity,
                    partialTick
                );

            state.shadowPieces.clear();
            state.outlineColor = EntityRenderState.NO_OUTLINE;
            state.lightCoords = LightCoordsUtil.FULL_BRIGHT;
            state.nameTag = null;

            if (state instanceof LivingEntityRenderState living) face(living);

            state.setData(
                SILHOUETTE,
                silhouette
            );

            return state;
        } catch (RuntimeException error) {
            LOGGER.warn(
                "Could not draw {} in the bestiary",
                EntityType.getKey(entity.getType()),
                error
            );

            entity = null;

            return null;
        }
    }

    private static void face(LivingEntityRenderState state) {
        state.bodyRot = 180.0F;
        state.yRot = 0.0F;
        state.xRot = 0.0F;
        state.boundingBoxWidth /= state.scale;
        state.boundingBoxHeight /= state.scale;
        state.scale = 1.0F;
    }
}
