package pl.betterpainting.hud;

import net.fabricmc.loader.api.FabricLoader;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Zapis w config/betterhud.txt, np. "FPS=true". */
public final class HudConfig {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("betterhud.txt");

    private HudConfig() {}

    public static void load() {
        try {
            if (!Files.exists(FILE)) return;
            for (String line : Files.readAllLines(FILE, StandardCharsets.UTF_8)) {
                String[] kv = line.split("=", 2);
                if (kv.length != 2) continue;
                for (HudElement e : HudElement.values()) {
                    if (e.name().equals(kv[0].trim())) e.enabled = Boolean.parseBoolean(kv[1].trim());
                }
            }
        } catch (Exception ignored) {}
    }

    public static void save() {
        try {
            StringBuilder sb = new StringBuilder();
            for (HudElement e : HudElement.values()) sb.append(e.name()).append('=').append(e.enabled).append('\n');
            Files.writeString(FILE, sb.toString(), StandardCharsets.UTF_8);
        } catch (Exception ignored) {}
    }
}
