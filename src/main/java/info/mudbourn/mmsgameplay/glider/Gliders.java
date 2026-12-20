package info.mudbourn.mmsgameplay.glider;

public final class Gliders {

    private Gliders() {}

    public static void register() {
        GlideSounds.register();

        GlideDataComponents.register();

        GlideStats.register();

        GlideEntities.register();

        GlideItems.register();
    }
}
