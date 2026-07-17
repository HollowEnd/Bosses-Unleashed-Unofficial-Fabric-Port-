package com.min01.unleashed.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import net.fabricmc.loader.api.FabricLoader;

/** Dependency-free reader for the upstream bosses-unleashed.toml settings. */
public final class UnleashedConfig
{
    public static final Value<Boolean> cameraShakes = new Value<>(true);
    public static final Value<Boolean> shaderEffects = new Value<>(true);
    public static final Value<Boolean> spawnJellyfish = new Value<>(true);
    public static final Value<Double> wormholeSpawnChance = new Value<>(1.0D);
    public static final Value<Double> celestialJellyfishHealth = new Value<>(200.0D);
    public static final Value<Double> celestialJellyfishDamage = new Value<>(25.0D);
    public static final Value<Double> madLumberjackHealth = new Value<>(500.0D);
    public static final Value<Double> madLumberjackDamage = new Value<>(10.0D);
    public static final Value<Integer> phaseOneDealTime = new Value<>(250);
    public static final Value<Integer> phaseTwoDealTime = new Value<>(150);

    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("bosses-unleashed.toml");

    private UnleashedConfig() {}

    public static void load()
    {
        Map<String, String> values = new HashMap<>();
        if (Files.isRegularFile(PATH))
        {
            try
            {
                for (String raw : Files.readAllLines(PATH, StandardCharsets.UTF_8))
                {
                    String line = raw.split("#", 2)[0].trim();
                    int equals = line.indexOf('=');
                    if (equals > 0)
                    {
                        values.put(line.substring(0, equals).trim(), line.substring(equals + 1).trim());
                    }
                }
            }
            catch (IOException exception)
            {
                System.err.println("[Bosses Unleashed] Could not read config: " + exception.getMessage());
            }
        }

        cameraShakes.set(parseBoolean(values, "cameraShakes", true));
        shaderEffects.set(parseBoolean(values, "shaderEffects", true));
        spawnJellyfish.set(parseBoolean(values, "spawnJellyfish", true));
        wormholeSpawnChance.set(clamp(parseDouble(values, "wormholeSpawnChance", 1.0D), 0.0D, 100.0D));
        celestialJellyfishHealth.set(clamp(parseDouble(values, "celestialJellyfishHealth", 200.0D), 1.0D, 1000000.0D));
        celestialJellyfishDamage.set(clamp(parseDouble(values, "celestialJellyfishDamage", 25.0D), 0.0D, 1000000.0D));
        madLumberjackHealth.set(clamp(parseDouble(values, "madLumberjackHealth", 500.0D), 1.0D, 1000000.0D));
        madLumberjackDamage.set(clamp(parseDouble(values, "madLumberjackDamage", 10.0D), 0.0D, 1000000.0D));
        phaseOneDealTime.set(clamp(parseInt(values, "phaseOneDealTime", 250), 0, 1000));
        phaseTwoDealTime.set(clamp(parseInt(values, "phaseTwoDealTime", 150), 0, 1000));
        save();
    }

    private static void save()
    {
        String text = "# Bosses Unleashed common settings\n[Settings]\n"
            + "cameraShakes = " + cameraShakes.get() + "\n"
            + "shaderEffects = " + shaderEffects.get() + "\n"
            + "spawnJellyfish = " + spawnJellyfish.get() + "\n"
            + "# Chance (0-100 percent) for a naturally spawning Enderman-type mob in the End to become a wormhole.\n"
            + "wormholeSpawnChance = " + wormholeSpawnChance.get() + "\n"
            + "# Celestial Jellyfish base attributes.\n"
            + "celestialJellyfishHealth = " + celestialJellyfishHealth.get() + "\n"
            + "celestialJellyfishDamage = " + celestialJellyfishDamage.get() + "\n"
            + "# Mad Lumberjack base attributes.\n"
            + "madLumberjackHealth = " + madLumberjackHealth.get() + "\n"
            + "madLumberjackDamage = " + madLumberjackDamage.get() + "\n"
            + "phaseOneDealTime = " + phaseOneDealTime.get() + "\n"
            + "phaseTwoDealTime = " + phaseTwoDealTime.get() + "\n";
        try
        {
            Files.createDirectories(PATH.getParent());
            Files.writeString(PATH, text, StandardCharsets.UTF_8);
        }
        catch (IOException exception)
        {
            System.err.println("[Bosses Unleashed] Could not write config: " + exception.getMessage());
        }
    }

    private static boolean parseBoolean(Map<String, String> values, String key, boolean fallback)
    {
        String value = values.get(key);
        return value == null ? fallback : Boolean.parseBoolean(value);
    }

    private static double parseDouble(Map<String, String> values, String key, double fallback)
    {
        try { return Double.parseDouble(values.get(key)); }
        catch (RuntimeException ignored) { return fallback; }
    }

    private static int parseInt(Map<String, String> values, String key, int fallback)
    {
        try { return Integer.parseInt(values.get(key)); }
        catch (RuntimeException ignored) { return fallback; }
    }

    private static double clamp(double value, double min, double max) { return Math.max(min, Math.min(max, value)); }
    private static int clamp(int value, int min, int max) { return Math.max(min, Math.min(max, value)); }

    public static final class Value<T>
    {
        private T value;
        private Value(T value) { this.value = value; }
        public T get() { return this.value; }
        private void set(T value) { this.value = value; }
    }
}
