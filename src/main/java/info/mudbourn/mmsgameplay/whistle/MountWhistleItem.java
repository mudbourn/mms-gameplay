package info.mudbourn.mmsgameplay.whistle;

import info.mudbourn.mmsgameplay.MmsGameplay;
import java.util.List;
import java.util.UUID;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;
import org.jspecify.annotations.Nullable;

public class MountWhistleItem extends Item {

    private static final TagKey<DimensionType> SILENT = TagKey.create(
        Registries.DIMENSION_TYPE,
        MmsGameplay.id("no_mount_whistle")
    );

    private static final int COOLDOWN = 60;

    public MountWhistleItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player user, InteractionHand hand) {
        if (!(user instanceof ServerPlayer player)) {
            return InteractionResult.SUCCESS;
        }

        if (!isSilent(player) && !player.isSecondaryUseActive() && ServerPlayNetworking.canSend(player, MountList.TYPE)) {
            List<MountList.Mount> mounts = MountCalls.list(player);
            if (mounts.size() > 1) {
                ServerPlayNetworking.send(
                    player,
                    new MountList(mounts)
                );

                return InteractionResult.SUCCESS_SERVER;
            }
        }

        blow(
            player,
            hand,
            null
        );

        return InteractionResult.SUCCESS_SERVER;
    }

    public static void answer(ServerPlayer player, @Nullable UUID mount) {
        if (!player.isAlive() || player.isSpectator()) {
            return;
        }

        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack stack = player.getItemInHand(hand);
            if (stack.getItem() instanceof MountWhistleItem && !player.getCooldowns().isOnCooldown(stack)) {
                blow(
                    player,
                    hand,
                    mount
                );

                return;
            }
        }
    }

    private static void blow(ServerPlayer player, InteractionHand hand, @Nullable UUID mount) {
        ItemStack stack = player.getItemInHand(hand);

        player.level().playSound(
            null,
            player,
            WhistleContent.BLOW.value(),
            SoundSource.PLAYERS,
            1.0F,
            1.0F
        );

        player.getCooldowns().addCooldown(
            stack,
            COOLDOWN
        );

        if (isSilent(player)) {
            player.sendOverlayMessage(Component.translatable("item.mms_gameplay.mount_whistle.silent"));
            return;
        }

        if (MountCalls.call(player, mount)) {
            player.awardStat(Stats.ITEM_USED.get(stack.getItem()));

            stack.hurtAndBreak(
                1,
                player,
                hand
            );
        }
    }

    private static boolean isSilent(ServerPlayer player) {
        return player.level().dimensionTypeRegistration().is(SILENT);
    }
}
