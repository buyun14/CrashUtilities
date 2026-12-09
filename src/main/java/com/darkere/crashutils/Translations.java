package com.darkere.crashutils;

import com.google.gson.JsonObject;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.GsonHelper;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Objects;

public final class Translations {
    private static final String PREFIX = CrashUtils.MODID + ".";
    private static final JsonObject ENGLISH = loadEnglish();

    private Translations() {
    }

    public static MutableComponent text(String key, Object... args) {
        String fullKey = PREFIX + key;
        return Component.translatableWithFallback(fullKey, GsonHelper.getAsString(ENGLISH, fullKey, fullKey), args);
    }

    public static Component chunkState(String state) {
        if (state == null) {
            return text("gui.chunk.state.unknown");
        }
        String key = "gui.chunk.state." + state.toLowerCase(Locale.ROOT);
        return ENGLISH.has(PREFIX + key) ? text(key) : Component.literal(state);
    }

    private static JsonObject loadEnglish() {
        String path = "/assets/" + CrashUtils.MODID + "/lang/en_us.json";
        try (var stream = Objects.requireNonNull(Translations.class.getResourceAsStream(path), path);
             var reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            return GsonHelper.parse(reader);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read " + path, e);
        }
    }
}
