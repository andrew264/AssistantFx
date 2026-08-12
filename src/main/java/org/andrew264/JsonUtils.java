package org.andrew264;

import kotlinx.serialization.json.JsonElement;
import kotlinx.serialization.json.JsonObject;
import kotlinx.serialization.json.JsonPrimitive;

public class JsonUtils {
    public static Float getFloat(JsonElement element, String key) {
        if (!(element instanceof JsonObject obj)) return null;
        JsonElement val = obj.get(key);
        if (!(val instanceof JsonPrimitive prim)) return null;
        try {
            return Float.parseFloat(prim.getContent());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}