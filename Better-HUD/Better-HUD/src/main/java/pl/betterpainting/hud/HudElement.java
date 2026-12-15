package pl.betterpainting.hud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;

public enum HudElement {
    FPS("FPS"),
    MS("MS"),
    COORDS("Kordy");

    public final String label;
    public boolean enabled;

    HudElement(String label) {
        this.label = label;
    }

    /** Tekst wyswietlany na HUD. */
    public String text(MinecraftClient mc) {
        switch (this) {
            case FPS:
                return mc.getCurrentFps() + " FPS";
            case MS: {
                int ms = 0;
                if (mc.player != null && mc.getNetworkHandler() != null) {
                    PlayerListEntry e = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
                    if (e != null) ms = e.getLatency();
                }
                return ms + " ms";
            }
            default: {
                if (mc.player == null) return "XYZ: -";
                return String.format("XYZ: %.1f %.1f %.1f", mc.player.getX(), mc.player.getY(), mc.player.getZ());
            }
        }
    }
}
