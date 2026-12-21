package info.mudbourn.mmsgameplay.advancement;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class AdvancementRewrites {

    private static final Logger LOGGER = LoggerFactory.getLogger(AdvancementRewrites.class);

    private AdvancementRewrites() {}

    public static Advancement apply(HolderLookup.Provider registries, Identifier id, Advancement advancement) {
        String path = "/data/mms_gameplay/advancement_rewrite/" + id.getNamespace() + "/" + id.getPath() + ".json";
        InputStream stream = AdvancementRewrites.class.getResourceAsStream(path);
        if (stream == null) {
            return advancement;
        }
        try (Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            JsonElement json = JsonParser.parseReader(reader);
            return Advancement.CODEC.parse(RegistryOps.create(JsonOps.INSTANCE, registries), json)
                .resultOrPartial(error -> LOGGER.error("Rewrite of {} did not load: {}", id, error))
                .orElse(advancement);
        } catch (Exception exception) {
            LOGGER.error("Rewrite of {} did not load", id, exception);
            return advancement;
        }
    }
}
