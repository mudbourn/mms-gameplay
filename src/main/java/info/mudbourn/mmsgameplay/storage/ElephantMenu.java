package info.mudbourn.mmsgameplay.storage;

import info.mudbourn.mmsgameplay.MmsGameplay;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuType;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;

public final class ElephantMenu extends AbstractContainerMenu {

    public record Opening(int elephant, int slots) {

        private static final StreamCodec<RegistryFriendlyByteBuf, Opening> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            Opening::elephant,
            ByteBufCodecs.VAR_INT,
            Opening::slots,
            Opening::new
        );
    }

    public static final int CHEST_SLOTS = 27;

    public static final int CONTAINER_SIZE = 29;

    public static final int FIRST_EXTRA_SLOT = 27;

    private static final int SADDLE = 25;

    private static final int BANNER = 26;

    private static final int GEAR_SLOTS = 2;

    private static final int PLAYER_TOP = 84;

    private static final double REACH = 8.0;

    private static final Identifier SADDLE_ICON = Identifier.withDefaultNamespace("container/slot/saddle");

    private static final Identifier BANNER_ICON = Identifier.withDefaultNamespace("container/slot/banner");

    public static final MenuType<ElephantMenu> TYPE = Registry.register(
        BuiltInRegistries.MENU,
        MmsGameplay.id("elephant"),
        new ExtendedMenuType<>(
            ElephantMenu::forClient,
            Opening.CODEC
        )
    );

    private final Container container;

    private final @Nullable TamableAnimal elephant;

    private final int slotCount;

    private ElephantMenu(
        int id,
        Inventory inventory,
        Container container,
        @Nullable TamableAnimal elephant,
        int slotCount
    ) {
        super(TYPE, id);

        this.container = container;
        this.elephant = elephant;
        this.slotCount = slotCount;

        addSlot(new GearSlot(
            container,
            SADDLE,
            18,
            SADDLE_ICON
        ));

        addSlot(new GearSlot(
            container,
            BANNER,
            36,
            BANNER_ICON
        ));

        StorageRows.add(
            container,
            slotCount,
            slot -> slot < SADDLE ? slot : slot + GEAR_SLOTS,
            this::addSlot
        );

        addStandardInventorySlots(
            inventory,
            8,
            PLAYER_TOP + StorageRows.extraHeight(slotCount)
        );
    }

    public static void register() {}

    public static void open(ServerPlayer player, TamableAnimal elephant, Container container, boolean chested) {
        int slots = chested ? CHEST_SLOTS : 0;

        player.openMenu(new ExtendedMenuProvider<Opening>() {

            @Override
            public Opening getScreenOpeningData(ServerPlayer viewer) {
                return new Opening(
                    elephant.getId(),
                    slots
                );
            }

            @Override
            public Component getDisplayName() {
                return elephant.getDisplayName();
            }

            @Override
            public AbstractContainerMenu createMenu(int id, Inventory inventory, Player viewer) {
                return new ElephantMenu(
                    id,
                    inventory,
                    container,
                    elephant,
                    slots
                );
            }
        });
    }

    public @Nullable TamableAnimal elephant() {
        return elephant;
    }

    public int slotCount() {
        return slotCount;
    }

    @Override
    public boolean stillValid(Player player) {
        return elephant != null
            && elephant.isAlive()
            && elephant.isOwnedBy(player)
            && elephant.distanceTo(player) < REACH
            && (!(elephant instanceof ElephantChest chest) || chest.mmsGameplay$isChested() == slotCount > 0);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }

        ItemStack stack = slot.getItem();
        ItemStack before = stack.copy();
        int carried = GEAR_SLOTS + slotCount;

        boolean moved = index < carried
            ? moveItemStackTo(stack, carried, slots.size(), true)
            : moveItemStackTo(stack, 0, carried, false);

        if (!moved) {
            return ItemStack.EMPTY;
        }

        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }

        return before;
    }

    private static ElephantMenu forClient(int id, Inventory inventory, Opening opening) {
        return new ElephantMenu(
            id,
            inventory,
            new SimpleContainer(CONTAINER_SIZE),
            inventory.player.level().getEntity(opening.elephant()) instanceof TamableAnimal animal ? animal : null,
            opening.slots()
        );
    }

    private static final class GearSlot extends Slot {

        private final int kind;

        private final Identifier icon;

        private GearSlot(Container container, int kind, int y, Identifier icon) {
            super(container, kind, 8, y);

            this.kind = kind;
            this.icon = icon;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return kind == SADDLE ? stack.is(Items.SADDLE) : stack.is(ItemTags.BANNERS);
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }

        @Override
        public Identifier getNoItemIcon() {
            return icon;
        }
    }
}
