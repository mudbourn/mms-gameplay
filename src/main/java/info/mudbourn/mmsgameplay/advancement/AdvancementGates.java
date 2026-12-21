package info.mudbourn.mmsgameplay.advancement;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.AdvancementTree;
import net.minecraft.resources.Identifier;

public final class AdvancementGates {

    private static final Map<Identifier, Identifier> GATES = new HashMap<>();

    private static final Map<Identifier, Set<Identifier>> GATED = new HashMap<>();

    private AdvancementGates() {}

    static void add(Identifier row, Identifier gate) {
        GATES.put(
            row,
            gate
        );

        GATED
            .computeIfAbsent(
                gate,
                key -> new HashSet<>()
            )
            .add(row);
    }

    public static Set<Identifier> behind(Identifier gate) {
        return GATED.getOrDefault(
            gate,
            Set.of()
        );
    }

    public static boolean shows(
        AdvancementTree tree,
        AdvancementNode node,
        Predicate<AdvancementNode> done
    ) {
        for (AdvancementNode step = node; step != null; step = step.parent()) {
            Identifier gateId = GATES.get(step.holder().id());
            AdvancementNode gate = gateId == null ? null : tree.get(gateId);

            if (gate != null && !done.test(gate)) return earned(
                node,
                done
            );
        }

        return true;
    }

    private static boolean earned(AdvancementNode node, Predicate<AdvancementNode> done) {
        if (done.test(node)) return true;

        for (AdvancementNode child : node.children()) {
            if (earned(
                child,
                done
            )) return true;
        }

        return false;
    }
}
