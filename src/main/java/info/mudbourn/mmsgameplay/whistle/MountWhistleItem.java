package info.mudbourn.mmsgameplay.whistle;

import info.mudbourn.mmsgameplay.MmsGameplay;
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

        ItemStack stack = player.getItemInHand(hand);

        level.playSound(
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

        if (level.dimensionTypeRegistration().is(SILENT)) {
            player.sendOverlayMessage(Component.translatable("item.mms_gameplay.mount_whistle.silent"));

            return InteractionResult.SUCCESS_SERVER;
        }

        if (MountCalls.call(player)) {
            player.awardStat(Stats.ITEM_USED.get(this));

            stack.hurtAndBreak(
                1,
                player,
                hand
            );
        }

        return InteractionResult.SUCCESS_SERVER;
    }
}
