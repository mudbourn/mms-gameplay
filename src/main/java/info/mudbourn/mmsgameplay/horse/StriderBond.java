package info.mudbourn.mmsgameplay.horse;

import info.mudbourn.mmsgameplay.MmsGameplay;
import java.util.UUID;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Strider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

public final class StriderBond {

    private static final AttachmentType<UUID> OWNER = AttachmentRegistry.create(
        MmsGameplay.id("strider_owner"),
        builder -> builder
            .persistent(UUIDUtil.CODEC)
            .syncWith(
                UUIDUtil.STREAM_CODEC,
                AttachmentSyncPredicate.all()
            )
    );

    private static final int TAME_ODDS = 3;

    private static final float HEALING = 4.0F;

    private StriderBond() {}

    public static void register() {
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) ->
            !(entity.getVehicle() instanceof Strider) || !source.is(DamageTypeTags.IS_FIRE));
    }

    public static boolean isOwned(Strider strider) {
        return strider.hasAttached(OWNER);
    }

    public static @Nullable EntityReference<LivingEntity> owner(Strider strider) {
        UUID owner = strider.getAttached(OWNER);

        return owner == null ? null : EntityReference.of(owner);
    }

    public static boolean wantsFood(Strider strider) {
        return !strider.isBaby() && (!isOwned(strider) || strider.getHealth() < strider.getMaxHealth());
    }

    public static InteractionResult feed(Strider strider, Player player, ItemStack food) {
        if (!(strider.level() instanceof ServerLevel level) || !(player instanceof ServerPlayer tamer)) {
            return InteractionResult.SUCCESS;
        }

        food.consume(1, player);
        strider.setPersistenceRequired();
        strider.playSound(SoundEvents.STRIDER_EAT);

        if (isOwned(strider)) {
            strider.heal(HEALING);
        } else if (strider.getRandom().nextInt(TAME_ODDS) == 0) {
            strider.setAttached(
                OWNER,
                tamer.getUUID()
            );

            CriteriaTriggers.TAME_ANIMAL.trigger(
                tamer,
                strider
            );

            puff(level, strider, ParticleTypes.HEART);
        } else {
            puff(level, strider, ParticleTypes.SMOKE);
        }

        return InteractionResult.SUCCESS_SERVER;
    }

    public static void shieldRiders(Strider strider) {
        for (Entity passenger : strider.getPassengers()) {
            if (passenger.isOnFire()) {
                passenger.clearFire();
            }
        }
    }

    private static void puff(ServerLevel level, Strider strider, ParticleOptions particle) {
        level.sendParticles(
            particle,
            strider.getX(),
            strider.getY(0.8),
            strider.getZ(),
            7,
            strider.getBbWidth() / 2.0,
            strider.getBbHeight() / 4.0,
            strider.getBbWidth() / 2.0,
            0.02
        );
    }
}
