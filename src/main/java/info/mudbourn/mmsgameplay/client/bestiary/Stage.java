package info.mudbourn.mmsgameplay.client.bestiary;

enum Stage {
    UNKNOWN(0xFF707070),
    SEEN(0xFFB8B8B8),
    KNOWN(0xFFFFFFFF);

    private final int color;

    Stage(int color) {
        this.color = color;
    }

    int color() {
        return color;
    }
}
