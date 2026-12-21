package info.mudbourn.mmsgameplay.bestiary;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

record DropCount(
    int min,
    int max
) {

    static final DropCount ONE = new DropCount(
        1,
        1
    );

    static DropCount read(JsonElement json) {
        if (json == null) return ONE;
        if (json.isJsonPrimitive()) return new DropCount(
            Math.round(json.getAsFloat()),
            Math.round(json.getAsFloat())
        );
        if (!(json instanceof JsonObject object)) return ONE;
        if (object.has("value")) return read(object.get("value"));
        if (object.has("n")) return new DropCount(
            0,
            read(object.get("n")).max
        );
        if (object.has("min") && object.has("max")) return new DropCount(
            read(object.get("min")).min,
            read(object.get("max")).max
        );

        return ONE;
    }
}
