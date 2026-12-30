package info.mudbourn.mmsgameplay;

import info.mudbourn.mmsgameplay.advancement.BestiaryMilestones;
import info.mudbourn.mmsgameplay.advancement.DishBook;
import info.mudbourn.mmsgameplay.advancement.KindCounts;
import info.mudbourn.mmsgameplay.bestiary.Bestiary;
import info.mudbourn.mmsgameplay.bundle.BundleOpening;
import info.mudbourn.mmsgameplay.combatclass.CombatClasses;
import info.mudbourn.mmsgameplay.ghast.GhastBoost;
import info.mudbourn.mmsgameplay.glider.Gliders;
import info.mudbourn.mmsgameplay.horse.CamelOwners;
import info.mudbourn.mmsgameplay.horse.ElephantCharge;
import info.mudbourn.mmsgameplay.horse.StriderBond;
import info.mudbourn.mmsgameplay.horse.TameFood;
import info.mudbourn.mmsgameplay.storage.ElephantMenu;
import info.mudbourn.mmsgameplay.storage.MountStorage;
import info.mudbourn.mmsgameplay.thermal.ThermalProfiles;
import info.mudbourn.mmsgameplay.whistle.WhistleContent;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.Identifier;

public class MmsGameplay implements ModInitializer {

    public static final String MOD_ID = "mms_gameplay";

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(
            MOD_ID,
            path
        );
    }

    @Override
    public void onInitialize() {
        GhastBoost.register();

        Gliders.register();

        WhistleContent.register();

        TameFood.register();

        CamelOwners.register();

        StriderBond.register();

        ElephantCharge.register();

        MountStorage.register();

        ElephantMenu.register();

        BundleOpening.register();

        DishBook.register();

        Bestiary.register();

        BestiaryMilestones.register();

        KindCounts.register();

        CombatClasses.register();

        if (FabricLoader.getInstance().isModLoaded("thermoo")) {
            ThermalProfiles.register();
        }
    }
}
