package info.mudbourn.mmsgameplay.bestiary;

import info.mudbourn.mmsgameplay.mixin.bestiary.MobGoalsAccessor;
import info.mudbourn.mmsgameplay.mixin.bestiary.NearestAttackableTargetGoalAccessor;
import io.netty.buffer.ByteBuf;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;

public enum Disposition {
    HOSTILE(0xFFFF5555),
    NEUTRAL(0xFFFFAA00),
    PASSIVE(0xFF55FF55);

    public static final StreamCodec<ByteBuf, Disposition> CODEC = ByteBufCodecs.idMapper(
        id -> values()[id],
        Disposition::ordinal
    );

    private final int color;

    Disposition(int color) {
        this.color = color;
    }

    public int color() {
        return color;
    }

    public Component label() {
        return Component.translatable("gui.mms_gameplay.bestiary." + name().toLowerCase(Locale.ROOT));
    }

    public static Disposition of(Mob mob) {
        EntityType<?> type = mob.getType();

        if (type.builtInRegistryHolder().is(BestiaryTags.HOSTILE)) return HOSTILE;
        if (type.builtInRegistryHolder().is(BestiaryTags.NEUTRAL)) return NEUTRAL;
        if (type.builtInRegistryHolder().is(BestiaryTags.PASSIVE)) return PASSIVE;
        if (mob instanceof NeutralMob) return NEUTRAL;
        if (mob instanceof Enemy) return HOSTILE;
        if (type.getCategory() == MobCategory.MONSTER || huntsPlayers(mob)) return HOSTILE;

        return fightsBack(mob) ? NEUTRAL : PASSIVE;
    }

    private static boolean huntsPlayers(Mob mob) {
        return targetGoals(mob).getAvailableGoals().stream().anyMatch(
            wrapped -> wrapped.getGoal() instanceof NearestAttackableTargetGoal<?> goal
                && Player.class.isAssignableFrom(((NearestAttackableTargetGoalAccessor) goal).mmsGameplay$targetType())
        );
    }

    private static boolean fightsBack(Mob mob) {
        return targetGoals(mob).getAvailableGoals().stream().anyMatch(
            wrapped -> wrapped.getGoal() instanceof HurtByTargetGoal
        );
    }

    private static GoalSelector targetGoals(Mob mob) {
        return ((MobGoalsAccessor) mob).mmsGameplay$targetSelector();
    }
}
