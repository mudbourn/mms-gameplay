package info.mudbourn.mmsgameplay.bundle;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.item.ItemStack;

public final class BundleOpening {

    private static final int CONVERT_INTERVAL = 20;

    private BundleOpening() {}

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTickCount() % CONVERT_INTERVAL != 0) {
                return;
            }

            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                BundleConversion.convertInventory(player);
            }
        });
    }

    public static void open(ServerPlayer player, InteractionHand hand) {
        ItemStack bundle = player.getItemInHand(hand);
        BundleConversion.convert(player, bundle);
        BundleContainer container = new BundleContainer(bundle);
        player.openMenu(new SimpleMenuProvider(
            (id, inventory, who) -> new BundleMenu(id, inventory, container, bundle, hand),
            bundle.getHoverName()
        ));
    }
}
