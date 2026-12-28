package com.yanostar.ynsafkguard.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

public final class ConfigManager {
    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .registerTypeAdapter(ActivationMode.class, new ActivationModeAdapter())
            .registerTypeAdapter(HudPosition.class, new HudPositionAdapter())
            .create();
    private static GuardConfig config = new GuardConfig();

    private ConfigManager() {
    }

    public static GuardConfig get() {
        return config;
    }

    private static Path configPath() {
        return FabricLoader.getInstance().getConfigDir().resolve("ynsafkguard.json");
    }

    public static void load() {
        Path path = configPath();
        if (Files.exists(path)) {
            try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                GuardConfig loaded = GSON.fromJson(reader, GuardConfig.class);
                if (loaded != null) {
                    config = loaded;
                }
            } catch (Exception ignored) {
                // Keep defaults when the file is unreadable or malformed.
            }
        }
        clamp();
        save();
    }

    public static void save() {
        clamp();
        Path path = configPath();
        try {
            Files.createDirectories(path.getParent());
            try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                GSON.toJson(config, writer);
            }
        } catch (IOException ignored) {
        }
    }

    private static void clamp() {
        config.lowHealthThreshold = clamp(config.lowHealthThreshold, 1, 20);
        config.lowHungerThreshold = clamp(config.lowHungerThreshold, 0, 20);
        config.lowTotemThreshold = clamp(config.lowTotemThreshold, 0, 64);
        config.creeperDistance = clamp(config.creeperDistance, 1, 32);
        config.fireballDistance = clamp(config.fireballDistance, 1, 48);
        config.fallHeight = clamp(config.fallHeight, 4, 128);
        config.fallTriggerPercent = clamp(config.fallTriggerPercent, 1, 100);
        config.fpsLimit = clamp(config.fpsLimit, 1, 60);
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    /**
     * Accepts both the new string form ("off", "singleplayer", "always") and the
     * old boolean form (true -> ALWAYS, false -> OFF) so existing config files
     * upgrade without losing settings.
     */
    private static final class ActivationModeAdapter extends TypeAdapter<ActivationMode> {
        @Override
        public void write(JsonWriter out, ActivationMode value) throws IOException {
            out.value((value == null ? ActivationMode.OFF : value).id());
        }

        @Override
        public ActivationMode read(JsonReader in) throws IOException {
            JsonToken token = in.peek();
            if (token == JsonToken.NULL) {
                in.nextNull();
                return ActivationMode.OFF;
            }
            if (token == JsonToken.BOOLEAN) {
                return in.nextBoolean() ? ActivationMode.ALWAYS : ActivationMode.OFF;
            }
            String raw = in.nextString();
            if (raw == null) {
                return ActivationMode.OFF;
            }
            String value = raw.trim().toLowerCase(Locale.ROOT);
            return switch (value) {
                case "true", "always", "on", "1" -> ActivationMode.ALWAYS;
                case "singleplayer", "single", "sp" -> ActivationMode.SINGLEPLAYER;
                default -> ActivationMode.OFF;
            };
        }
    }

    private static final class HudPositionAdapter extends TypeAdapter<HudPosition> {
        @Override
        public void write(JsonWriter out, HudPosition value) throws IOException {
            out.value((value == null ? HudPosition.CENTER_LOWER : value).id());
        }

        @Override
        public HudPosition read(JsonReader in) throws IOException {
            JsonToken token = in.peek();
            if (token == JsonToken.NULL) {
                in.nextNull();
                return HudPosition.CENTER_LOWER;
            }
            String raw = in.nextString();
            if (raw == null) {
                return HudPosition.CENTER_LOWER;
            }
            return switch (raw.trim().toLowerCase(Locale.ROOT)) {
                case "top_left" -> HudPosition.TOP_LEFT;
                case "top_right" -> HudPosition.TOP_RIGHT;
                case "bottom_left" -> HudPosition.BOTTOM_LEFT;
                case "bottom_right" -> HudPosition.BOTTOM_RIGHT;
                case "center_upper" -> HudPosition.CENTER_UPPER;
                default -> HudPosition.CENTER_LOWER;
            };
        }
    }
}
