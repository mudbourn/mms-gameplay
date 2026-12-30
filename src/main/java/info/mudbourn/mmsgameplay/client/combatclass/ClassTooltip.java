package info.mudbourn.mmsgameplay.client.combatclass;

import info.mudbourn.mmsgameplay.combatclass.ClassGear;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

final class ClassTooltip {

    private static final List<ClassGear> WARRIORS = List.of(
        ClassGear.OFFENSIVE_WARRIOR,
        ClassGear.DEFENSIVE_WARRIOR
    );

    private ClassTooltip() {}

    static void register() {
        ItemTooltipCallback.EVENT.register((stack, context, type, lines) -> {
            if (stack.isEmpty()) return;

            String names = names(stack);

            if (names.isEmpty()) return;

            lines.add(
                Math.min(
                    1,
                    lines.size()
                ),
                Component
                    .translatable(
                        "combat_class.mms_gameplay.gear",
                        names
                    )
                    .withStyle(ChatFormatting.GOLD)
            );
        });
    }

    private static String names(ItemStack stack) {
        List<ClassGear> classes = ClassGear.of(
            stack,
            Minecraft.getInstance().level
        );

        boolean everyWarrior = classes.containsAll(WARRIORS);

        Stream<String> warriors = everyWarrior
            ? Stream.of("warrior")
            : Stream.empty();

        return Stream
            .concat(
                warriors,
                classes.stream()
                    .filter(found -> !everyWarrior || !WARRIORS.contains(found))
                    .map(ClassGear::id)
            )
            .map(id -> ClassText.of(id).getString())
            .collect(Collectors.joining(", "));
    }
}
