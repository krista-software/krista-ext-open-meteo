package app.krista.extensions.zzztestsandbox.zzzdeleteme.openmeteo.impl.transformers;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/** Null-safe JSON readers shared by the transformers. */
public final class JsonAccessors {

    private JsonAccessors() {
    }

    public static boolean isMissing(JsonObject json, String key) {
        return json == null || !json.has(key) || json.get(key).isJsonNull();
    }

    public static String getStringOrNull(JsonObject json, String key) {
        return isMissing(json, key) ? null : json.get(key).getAsString();
    }

    public static Double getDoubleOrNull(JsonObject json, String key) {
        if (isMissing(json, key)) {
            return null;
        }
        try {
            return json.get(key).getAsDouble();
        } catch (RuntimeException e) {
            return null;
        }
    }

    public static Integer getIntOrNull(JsonObject json, String key) {
        if (isMissing(json, key)) {
            return null;
        }
        try {
            return json.get(key).getAsInt();
        } catch (RuntimeException e) {
            return null;
        }
    }

    public static JsonObject getObjectOrNull(JsonObject json, String key) {
        if (isMissing(json, key) || !json.get(key).isJsonObject()) {
            return null;
        }
        return json.getAsJsonObject(key);
    }

    public static JsonArray getArrayOrNull(JsonObject json, String key) {
        if (isMissing(json, key) || !json.get(key).isJsonArray()) {
            return null;
        }
        return json.getAsJsonArray(key);
    }

    /** Element at {@code index} as a Double, or {@code null} when absent/null/not numeric. */
    public static Double elementAsDouble(JsonArray array, int index) {
        if (array == null || index < 0 || index >= array.size()) {
            return null;
        }
        JsonElement element = array.get(index);
        if (element == null || element.isJsonNull()) {
            return null;
        }
        try {
            return element.getAsDouble();
        } catch (RuntimeException e) {
            return null;
        }
    }

    /** Element at {@code index} as a String, or {@code null} when absent/null. */
    public static String elementAsString(JsonArray array, int index) {
        if (array == null || index < 0 || index >= array.size()) {
            return null;
        }
        JsonElement element = array.get(index);
        if (element == null || element.isJsonNull()) {
            return null;
        }
        try {
            return element.getAsString();
        } catch (RuntimeException e) {
            return null;
        }
    }

    /** Element at {@code index} as an Integer, or {@code null} when absent/null/not numeric. */
    public static Integer elementAsInt(JsonArray array, int index) {
        Double value = elementAsDouble(array, index);
        return value == null ? null : (int) Math.round(value);
    }
}
