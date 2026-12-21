package info.mudbourn.mmsgameplay.advancement;

import java.util.function.Predicate;
import net.minecraft.advancements.AdvancementNode;

public final class AdvancementReveal {

    private AdvancementReveal() {}

    public static boolean shows(
        AdvancementNode node,
        Predicate<AdvancementNode> done
    ) {
        AdvancementNode parent = node.parent();

        if (parent != null && done.test(parent)) return true;

        return earned(
            node,
            done
        );
    }

    private static boolean earned(
        AdvancementNode node,
        Predicate<AdvancementNode> done
    ) {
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
