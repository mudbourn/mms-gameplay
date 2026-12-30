package info.mudbourn.mmsgameplay.combatclass;

import info.mudbourn.mmsgameplay.MmsGameplay;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

final class ClassBuffs {

    private ClassBuffs() {}

    static void refresh(ServerPlayer player) {
        Optional<String> picked = CombatClasses.picked(player).map(ClassPick::combatClass);

        CombatClasses.all().forEach((id, combatClass) -> apply(
            player,
            id,
            combatClass.buffs(),
            picked.filter(id::equals).isPresent() && combatClass.foughtBy(player)
        ));
    }

    private static void apply(
        ServerPlayer player,
        String combatClass,
        List<CombatClass.Buff> buffs,
        boolean active
    ) {
        for (CombatClass.Buff buff : buffs) {
            AttributeInstance attribute = BuiltInRegistries.ATTRIBUTE
                .get(buff.attribute())
                .map(player::getAttribute)
                .orElse(null);

            if (attribute == null) continue;

            Identifier id = MmsGameplay.id("combat_class/" + combatClass);

            if (!active) {
                attribute.removeModifier(id);

                continue;
            }

            attribute.addOrUpdateTransientModifier(new AttributeModifier(
                id,
                buff.amount(),
                buff.operation()
            ));
        }
    }
}
