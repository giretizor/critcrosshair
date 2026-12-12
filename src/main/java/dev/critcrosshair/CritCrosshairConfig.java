package dev.critcrosshair;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public final class CritCrosshairConfig {
    public enum Shape { CROSS, DOT, CIRCLE }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("critcrosshair.json");
    private static CritCrosshairConfig instance = new CritCrosshairConfig();

    public static final int CRIT_COLOR = 0xFFFF0000;

    public Shape shape = Shape.CROSS;
    public int crossLength = 5;
    public int crossGap = 2;
    public int dotSize = 3;
    public int circleRadius = 6;
    public boolean critRedEnabled = true;
    public int baseColor = 0xFFFFFFFF;

    public static CritCrosshairConfig get() {
        return instance;
    }

    public static void load() {
        if (Files.exists(PATH)) {
            try (Reader reader = Files.newBufferedReader(PATH)) {
                CritCrosshairConfig loaded = GSON.fromJson(reader, CritCrosshairConfig.class);
                if (loaded != null) instance = loaded;
            } catch (Exception e) {
                System.err.println("[CritCrosshair] Failed to read config, using defaults: " + e);
                instance = new CritCrosshairConfig();
            }
        }
        instance.sanitize();
        save();
    }

    public static void save() {
        instance.sanitize();
        try {
            Files.createDirectories(PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(PATH)) {
                GSON.toJson(instance, writer);
            }
        } catch (IOException e) {
            System.err.println("[CritCrosshair] Failed to save config: " + e);
        }
    }

    public static void reset() {
        instance = new CritCrosshairConfig();
        save();
    }

    private void sanitize() {
        if (shape == null) shape = Shape.CROSS;
        crossLength = clamp(crossLength, 1, 30);
        crossGap = clamp(crossGap, 0, 20);
        dotSize = clamp(dotSize, 1, 12);
        circleRadius = clamp(circleRadius, 2, 30);
        baseColor |= 0xFF000000;
    }

    private static int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }
}
