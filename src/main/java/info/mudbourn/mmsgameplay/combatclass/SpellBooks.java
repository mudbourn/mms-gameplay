package info.mudbourn.mmsgameplay.combatclass;

import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.spell_engine.api.spell.container.SpellContainerHelper;
import net.spell_engine.api.spell.registry.SpellRegistry;
import net.spell_engine.item.UniversalSpellBookItem;

final class SpellBooks {

    private SpellBooks() {}

    static ItemStack create(Level level, CombatClass.Book book) {
        ItemStack stack = CombatClass.stack(
            UniversalSpellBookItem.ID,
            1
        );

        if (stack.isEmpty() || !UniversalSpellBookItem.applyFromTag(
            stack,
            TagKey.create(
                SpellRegistry.KEY,
                book.pool()
            )
        )) return ItemStack.EMPTY;

        for (Identifier spell : book.spells()) SpellContainerHelper.addSpell(
            level,
            spell,
            stack
        );

        return stack;
    }
}
