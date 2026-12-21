package info.mudbourn.mmsgameplay.client.bestiary;

import info.mudbourn.mmsgameplay.bestiary.Disposition;
import info.mudbourn.mmsgameplay.bestiary.MobEntry;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.network.chat.Component;

final class BestiaryFilter {

    enum Found {
        ALL,
        DISCOVERED,
        MISSING;

        Component label() {
            return Names.text("filter." + name().toLowerCase(Locale.ROOT));
        }
    }

    String search = "";
    Optional<String> mod = Optional.empty();
    Optional<Disposition> disposition = Optional.empty();
    Found found = Found.ALL;

    static List<Optional<String>> mods() {
        return Stream
            .concat(
                Stream.of(Optional.<String>empty()),
                ClientBestiary
                    .entries()
                    .stream()
                    .map(Names::modOf)
                    .distinct()
                    .sorted(Comparator.comparing(
                        Names::mod,
                        String.CASE_INSENSITIVE_ORDER
                    ))
                    .map(Optional::of)
            )
            .toList();
    }

    static List<Optional<Disposition>> dispositions() {
        return Stream
            .concat(
                Stream.of(Optional.<Disposition>empty()),
                Arrays.stream(Disposition.values()).map(Optional::of)
            )
            .toList();
    }

    List<MobEntry> apply() {
        List<MobEntry> shown = ClientBestiary
            .entries()
            .stream()
            .filter(this::accepts)
            .toList();

        return Stream
            .concat(
                shown
                    .stream()
                    .filter(entry -> !unknown(entry))
                    .sorted(Comparator.comparing(
                        Names::mob,
                        String.CASE_INSENSITIVE_ORDER
                    )),
                shown.stream().filter(BestiaryFilter::unknown)
            )
            .toList();
    }

    private boolean accepts(MobEntry entry) {
        boolean unknown = unknown(entry);
        boolean discovered = ClientBestiary.discovered(entry);

        if (mod.isPresent() && !mod.get().equals(Names.modOf(entry))) return false;
        if (found == Found.DISCOVERED && !discovered) return false;
        if (found == Found.MISSING && discovered) return false;
        if (disposition.isPresent() && (unknown || disposition.get() != entry.disposition())) return false;

        return search.isBlank() || !unknown && Names
            .mob(entry)
            .toLowerCase(Locale.ROOT)
            .contains(search.strip().toLowerCase(Locale.ROOT));
    }

    private static boolean unknown(MobEntry entry) {
        return ClientBestiary.stage(entry) == Stage.UNKNOWN;
    }
}
