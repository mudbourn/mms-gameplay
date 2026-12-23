package info.mudbourn.mmsgameplay.whistle;

import info.mudbourn.mmsgameplay.MmsGameplay;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public final class WhistleContent {

    private static final Identifier WHISTLE_ID = MmsGameplay.id("mount_whistle");

    private static final Identifier BLOW_ID = MmsGameplay.id("item.mount_whistle.blow");

    public static final Holder<SoundEvent> BLOW = Registry.registerForHolder(
        BuiltInRegistries.SOUND_EVENT,
        BLOW_ID,
        SoundEvent.createVariableRangeEvent(BLOW_ID)
    );

    public static final Item MOUNT_WHISTLE = Registry.register(
        BuiltInRegistries.ITEM,
        WHISTLE_ID,
        new MountWhistleItem(new Item.Properties()
            .setId(ResourceKey.create(
                Registries.ITEM,
                WHISTLE_ID
            ))
            .durability(300)
            .repairable(Items.IRON_INGOT))
    );

    private WhistleContent() {}

    public static void register() {
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
            .register(output -> output.insertAfter(
                Items.NAME_TAG,
                MOUNT_WHISTLE
            ));

        Mounts.register();

        MountCalls.register();

        PayloadTypeRegistry.clientboundPlay().register(
            MountList.TYPE,
            MountList.CODEC
        );

        PayloadTypeRegistry.serverboundPlay().register(
            MountCall.TYPE,
            MountCall.CODEC
        );

        ServerPlayNetworking.registerGlobalReceiver(
            MountCall.TYPE,
            (call, context) -> MountWhistleItem.answer(
                context.player(),
                call.mount().orElse(null)
            )
        );
    }
}
