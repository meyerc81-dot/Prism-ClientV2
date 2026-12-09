package dev.prism;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class PrismConfig {
    public static boolean hud = true;
    public static boolean fps = true;
    public static boolean cps = true;
    public static boolean coords = true;
    public static boolean keystrokes = true;
    public static boolean clock = true;

    // Sky
    public static boolean nebula = true;
    public static boolean customSky = true;
    public static int skyPreset = 1;
    public static int speedIdx = 1;

    public static final String[] SKY_NAMES = {"Sunset", "Neon Purple", "Aqua", "Midnight", "Candy Pink"};
    private static final int[] SKY_COLORS = {0xFF7A59, 0x8A2BE2, 0x00C8FF, 0x0B1030, 0xFF6FB5};

    public static final String[] SPEED_NAMES = {"Slow", "Normal", "Fast"};
    private static final float[] SPEEDS = {0.5f, 1.0f, 2.5f};

    public static int skyColor() {
        return SKY_COLORS[Math.floorMod(skyPreset, SKY_COLORS.length)];
    }

    public static void nextSky() {
        skyPreset = (skyPreset + 1) % SKY_COLORS.length;
    }

    public static float speed() {
        return SPEEDS[Math.floorMod(speedIdx, SPEEDS.length)];
    }

    public static void nextSpeed() {
        speedIdx = (speedIdx + 1) % SPEEDS.length;
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("prism.properties");
    }

    public static void load() {
        Path f = file();
        if (!Files.exists(f)) return;
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(f)) {
            p.load(in);
        } catch (IOException e) {
            return;
        }
        hud = Boolean.parseBoolean(p.getProperty("hud", "true"));
        fps = Boolean.parseBoolean(p.getProperty("fps", "true"));
        cps = Boolean.parseBoolean(p.getProperty("cps", "true"));
        coords = Boolean.parseBoolean(p.getProperty("coords", "true"));
        keystrokes = Boolean.parseBoolean(p.getProperty("keystrokes", "true"));
        clock = Boolean.parseBoolean(p.getProperty("clock", "true"));
        nebula = Boolean.parseBoolean(p.getProperty("nebula", "true"));
        customSky = Boolean.parseBoolean(p.getProperty("customSky", "true"));
        try {
            skyPreset = Integer.parseInt(p.getProperty("skyPreset", "1"));
            speedIdx = Integer.parseInt(p.getProperty("speedIdx", "1"));
        } catch (NumberFormatException ignored) {
        }
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("hud", String.valueOf(hud));
        p.setProperty("fps", String.valueOf(fps));
        p.setProperty("cps", String.valueOf(cps));
        p.setProperty("coords", String.valueOf(coords));
        p.setProperty("keystrokes", String.valueOf(keystrokes));
        p.setProperty("clock", String.valueOf(clock));
        p.setProperty("nebula", String.valueOf(nebula));
        p.setProperty("customSky", String.valueOf(customSky));
        p.setProperty("skyPreset", String.valueOf(skyPreset));
        p.setProperty("speedIdx", String.valueOf(speedIdx));
        try (OutputStream out = Files.newOutputStream(file())) {
            p.store(out, "Prism Client");
        } catch (IOException ignored) {
        }
    }
}
