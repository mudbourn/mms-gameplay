package info.mudbourn.mmsgameplay.advancement;

import com.mojang.serialization.Codec;
import info.mudbourn.mmsgameplay.MmsGameplay;
import info.mudbourn.mmsgameplay.bestiary.Bestiary;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.EntityType;

public final class KindCounts {

    private static final Identifier FIRST_MONSTER = Identifier.withDefaultNamespace("adventure/kill_a_mob");
    private static final Identifier MONSTERS = Identifier.withDefaultNamespace("adventure/kill_all_mobs");
    private static final Identifier ANIMALS = Identifier.withDefaultNamespace("husbandry/bred_all_animals");
    private static final Identifier ARMOR_TRIM = Identifier.withDefaultNamespace("adventure/trim_with_any_armor_pattern");
    private static final String ANY = "any";
    private static final String KIND_PREFIX = "kind_";
    private static final AttachmentType<List<String>> BRED = AttachmentRegistry.create(
        MmsGameplay.id("bred_animals"),
        builder -> builder
            .persistent(Codec.STRING.listOf())
            .copyOnDeath()
    );

    private KindCounts() {}

    public static void register() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            countMonsters(handler.getPlayer());

            countAnimals(handler.getPlayer());
        });
    }

    public static void killed(
        ServerPlayer player,
        EntityType<?> type
    ) {
        if (player.getStats().getValue(Stats.ENTITY_KILLED.get(type)) == 1 && Bestiary.isMonster(type)) countMonsters(player);
    }

    public static void bred(
        ServerPlayer player,
        EntityType<?> type
    ) {
        String id = EntityType.getKey(type).toString();
        List<String> bred = player.getAttachedOrElse(
            BRED,
            List.of()
        );

        if (bred.contains(id)) return;

        List<String> updated = new ArrayList<>(bred);

        updated.add(id);

        player.setAttached(
            BRED,
            List.copyOf(updated)
        );

        countAnimals(player);
    }

    public static void trimmed(ServerPlayer player) {
        AdvancementGrants.award(
            player,
            ARMOR_TRIM,
            ANY
        );
    }

    private static void countMonsters(ServerPlayer player) {
        int kinds = Bestiary.monsterKinds(player);

        if (kinds > 0) AdvancementGrants.award(
            player,
            FIRST_MONSTER,
            ANY
        );

        reach(
            player,
            MONSTERS,
            kinds
        );
    }

    private static void countAnimals(ServerPlayer player) {
        Set<String> kinds = new HashSet<>(player.getAttachedOrElse(
            BRED,
            List.of()
        ));
        AdvancementHolder advancement = player.level().getServer().getAdvancements().get(ANIMALS);

        if (advancement == null) return;

        for (String criterion : player.getAdvancements().getOrStartProgress(advancement).getCompletedCriteria()) {
            if (!criterion.startsWith(KIND_PREFIX)) kinds.add(criterion);
        }

        reach(
            player,
            ANIMALS,
            kinds.size()
        );
    }

    private static void reach(
        ServerPlayer player,
        Identifier id,
        int kinds
    ) {
        AdvancementHolder advancement = player.level().getServer().getAdvancements().get(id);

        if (advancement == null) return;

        AdvancementProgress progress = player.getAdvancements().getOrStartProgress(advancement);

        for (int kind = 1; kind <= kinds && progress.getCriterion(KIND_PREFIX + kind) != null; kind++) {
            player.getAdvancements().award(
                advancement,
                KIND_PREFIX + kind
            );
        }
    }
}
