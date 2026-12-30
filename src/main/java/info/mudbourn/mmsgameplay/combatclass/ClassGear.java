package info.mudbourn.mmsgameplay.combatclass;

import info.mudbourn.mmsgameplay.MmsGameplay;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public enum ClassGear {

    OFFENSIVE_WARRIOR("offensive_warrior"),

    DEFENSIVE_WARRIOR("defensive_warrior"),

    BARD("bard"),

    PRIEST("priest"),

    PALADIN("paladin"),

    WIZARD("wizard");

    private static final boolean SPELLS = FabricLoader.getInstance().isModLoaded("spell_engine");

    private static final TagKey<Item> SPELL_SOURCES = TagKey.create(
        Registries.ITEM,
        MmsGameplay.id("combat_gear/spell_sources")
    );

    private final String id;
    private final TagKey<Item> gear;

    ClassGear(String id) {
        this.id = id;
        this.gear = TagKey.create(
            Registries.ITEM,
            MmsGameplay.id("combat_class/" + id)
        );
    }

    public String id() {
        return id;
    }

    public static List<ClassGear> of(ItemStack stack, Level level) {
        boolean spells = SPELLS && level != null && stack.is(SPELL_SOURCES);
        List<ClassGear> found = new ArrayList<>();

        for (ClassGear combatClass : values()) {
            if (stack.is(combatClass.gear) || spells && ClassSpells.teaches(
                stack,
                level,
                combatClass.id
            )) found.add(combatClass);
        }

        return found;
    }
}
