package com.rexcess1ve;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class Config {
    public enum Module {
        WATERMARK("Watermark"),
        FPS("FPS"),
        PING("Ping"),
        COORDS("Coordinates"),
        KEYSTROKES("Keystrokes"),
        CPS("CPS"),
        ARMOR("Armor Status"),
        POTIONS("Potion Effects"),
        TOTEMS("Totem Counter");

        public final String label;
        public boolean enabled = true;

        Module(String label) {
            this.label = label;
        }
    }

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("rexcess1ve.properties");

    public static void load() {
        if (!Files.exists(FILE)) return;
        Properties props = new Properties();
        try (Reader reader = Files.newBufferedReader(FILE)) {
            props.load(reader);
        } catch (IOException e) {
            return;
        }
        for (Module m : Module.values()) {
            m.enabled = Boolean.parseBoolean(props.getProperty(m.name(), "true"));
        }
    }

    public static void save() {
        Properties props = new Properties();
        for (Module m : Module.values()) {
            props.setProperty(m.name(), Boolean.toString(m.enabled));
        }
        try (Writer writer = Files.newBufferedWriter(FILE)) {
            props.store(writer, "Rexcess1ve Client");
        } catch (IOException e) {
            System.err.println("Rexcess1ve: config save failed: " + e.getMessage());
        }
    }
}
