package info.mudbourn.mmsgameplay.combatclass;

import io.github.apace100.origins.registry.ModComponents;
import net.minecraft.server.level.ServerPlayer;

final class OriginsPicked {

    private OriginsPicked() {}

    static boolean by(ServerPlayer player) {
        return ModComponents.ORIGIN.get(player).hasAllOrigins();
    }
}
