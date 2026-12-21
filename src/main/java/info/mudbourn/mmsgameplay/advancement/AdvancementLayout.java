package info.mudbourn.mmsgameplay.advancement;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.advancements.Advancement;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class AdvancementLayout {

    private static final Logger LOGGER = LoggerFactory.getLogger(AdvancementLayout.class);

    private static final String PATH = "/data/mms_gameplay/advancement_layout.json";

    private static final Set<String> PASSTHROUGH = new HashSet<>();

    private static boolean unfiltered;

    private static final Identifier ROOT = Identifier.fromNamespaceAndPath("mms_gameplay", "none");

    private static final Identifier DROP = Identifier.fromNamespaceAndPath("mms_gameplay", "drop");

    private static final Map<Identifier, Optional<Identifier>> KEEP = new HashMap<>();

    static {
        load();
    }

    private AdvancementLayout() {}

    public static Advancement apply(Identifier id, Advancement advancement) {
        Optional<Identifier> parent = KEEP.get(id);
        if (parent == null) {
            boolean passes = unfiltered || PASSTHROUGH.contains(id.getNamespace()) || advancement.display().isEmpty();
            return passes ? advancement : null;
        }
        if (parent.isPresent() && parent.get().equals(DROP)) {
            return null;
        }
        if (parent.isEmpty() || parent.equals(advancement.parent())) {
            return advancement;
        }
        if (parent.get().equals(ROOT)) {
            parent = Optional.empty();
        }
        return new Advancement(
            parent,
            advancement.display(),
            advancement.rewards(),
            advancement.criteria(),
            advancement.requirements(),
            advancement.sendsTelemetryEvent(),
            advancement.name()
        );
    }

    private static void load() {
        try (Reader reader = new InputStreamReader(AdvancementLayout.class.getResourceAsStream(PATH), StandardCharsets.UTF_8)) {
            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
            root.getAsJsonArray("passthrough").forEach(element -> PASSTHROUGH.add(element.getAsString()));
            root.getAsJsonObject("keep").entrySet().forEach(entry -> {
                String parent = entry.getValue().getAsString();
                KEEP.put(
                    Identifier.parse(entry.getKey()),
                    parent.isEmpty() ? Optional.empty() : Optional.of(switch (parent) {
                        case "-" -> ROOT;
                        case "x" -> DROP;
                        default -> Identifier.parse(parent);
                    })
                );
            });
            root.getAsJsonObject("gates").entrySet().forEach(entry -> AdvancementGates.add(
                Identifier.parse(entry.getKey()),
                Identifier.parse(entry.getValue().getAsString())
            ));
        } catch (Exception exception) {
            LOGGER.error("Could not read the advancement layout, so every modded advancement loads unfiltered", exception);
            unfiltered = true;
        }
    }
}
