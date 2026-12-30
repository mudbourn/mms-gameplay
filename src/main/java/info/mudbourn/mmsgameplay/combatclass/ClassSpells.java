package info.mudbourn.mmsgameplay.combatclass;

import info.mudbourn.mmsgameplay.MmsGameplay;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.spell_engine.api.spell.Spell;
import net.spell_engine.api.spell.SpellDataComponents;
import net.spell_engine.api.spell.container.SpellContainer;
import net.spell_engine.api.spell.registry.SpellRegistry;

final class ClassSpells {

    private ClassSpells() {}

    static boolean teaches(ItemStack stack, Level level, String combatClass) {
        SpellContainer container = stack.get(SpellDataComponents.SPELL_CONTAINER);

        if (container == null) return false;

        List<? extends Holder<Spell>> spells = spells(
            container,
            level
        );

        TagKey<Spell> taught = TagKey.create(
            SpellRegistry.KEY,
            MmsGameplay.id("combat_class/" + combatClass)
        );

        return !spells.isEmpty() && spells.stream().allMatch(spell -> spell.is(taught));
    }

    private static List<? extends Holder<Spell>> spells(SpellContainer container, Level level) {
        String pool = container.pool();

        if (pool != null && !pool.isEmpty()) return SpellRegistry.entries(
            level,
            pool
        );

        Registry<Spell> registry = SpellRegistry.from(level);

        return container.spell_ids()
            .stream()
            .map(Identifier::parse)
            .flatMap(spell -> registry.get(spell).stream())
            .toList();
    }
}
