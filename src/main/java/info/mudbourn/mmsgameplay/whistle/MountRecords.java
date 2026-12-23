package info.mudbourn.mmsgameplay.whistle;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import info.mudbourn.mmsgameplay.MmsGameplay;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

public final class MountRecords extends SavedData {

    public record Entry(
        UUID owner,
        String name,
        Optional<Identifier> type,
        ResourceKey<Level> dimension,
        BlockPos pos
    ) {

        public static final Codec<Entry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            UUIDUtil.STRING_CODEC.fieldOf("owner").forGetter(Entry::owner),
            Codec.STRING.fieldOf("name").forGetter(Entry::name),
            Identifier.CODEC.optionalFieldOf("type").forGetter(Entry::type),
            ResourceKey.codec(Registries.DIMENSION).fieldOf("dimension").forGetter(Entry::dimension),
            BlockPos.CODEC.fieldOf("pos").forGetter(Entry::pos)
        ).apply(
            instance,
            Entry::new
        ));
    }

    private static final Codec<MountRecords> CODEC = Codec.unboundedMap(
        UUIDUtil.STRING_CODEC,
        Entry.CODEC
    ).xmap(
        MountRecords::new,
        records -> records.entries
    );

    private static final SavedDataType<MountRecords> TYPE = new SavedDataType<>(
        MmsGameplay.id("named_mounts"),
        MountRecords::new,
        CODEC,
        DataFixTypes.LEVEL
    );

    private final Map<UUID, Entry> entries;

    private MountRecords() {
        this(Map.of());
    }

    private MountRecords(Map<UUID, Entry> entries) {
        this.entries = new HashMap<>(entries);
    }

    public static MountRecords get(MinecraftServer server) {
        return server.getDataStorage().computeIfAbsent(TYPE);
    }

    public Map<UUID, Entry> ownedBy(UUID owner) {
        Map<UUID, Entry> owned = new HashMap<>(this.entries);

        owned.values().removeIf(entry -> !entry.owner().equals(owner));

        return owned;
    }

    public void put(UUID mount, Entry entry) {
        Entry previous = this.entries.put(
            mount,
            entry
        );

        if (!entry.equals(previous)) {
            this.setDirty();
        }
    }

    public void remove(UUID mount) {
        if (this.entries.remove(mount) != null) {
            this.setDirty();
        }
    }
}
