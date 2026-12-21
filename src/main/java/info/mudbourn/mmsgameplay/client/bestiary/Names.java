package info.mudbourn.mmsgameplay.client.bestiary;

import info.mudbourn.mmsgameplay.bestiary.MobEntry;
import java.util.Arrays;
import java.util.stream.Collectors;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.biome.Biome;

final class Names {

    private Names() {}

    static Component text(String key, Object... arguments) {
        return Component.translatable(
            "gui.mms_gameplay.bestiary." + key,
            arguments
        );
    }

    static String modOf(MobEntry entry) {
        return EntityType.getKey(entry.type()).getNamespace();
    }

    static String mod(String namespace) {
        return FabricLoader
            .getInstance()
            .getModContainer(namespace)
            .map(mod -> mod.getMetadata().getName())
            .orElseGet(() -> title(namespace));
    }

    static String mob(MobEntry entry) {
        return entry.type().getDescription().getString();
    }

    static String biome(Holder<Biome> biome) {
        return biome
            .unwrapKey()
            .map(key -> Component
                .translatableWithFallback(
                    key.identifier().toLanguageKey("biome"),
                    place(key.identifier())
                )
                .getString())
            .orElse("");
    }

    static String place(Identifier id) {
        String path = id.getPath();

        return title(path.substring(path.lastIndexOf('/') + 1));
    }

    private static String title(String words) {
        return Arrays
            .stream(words.split("[_-]"))
            .filter(word -> !word.isEmpty())
            .map(word -> Character.toUpperCase(word.charAt(0)) + word.substring(1))
            .collect(Collectors.joining(" "));
    }
}
