package pl.betterpainting.hud;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;

public class BetterHud implements ClientModInitializer {
    private static final int PAD = 3;
    private static final int LINE = 12;

    // Popup (menu pod prawym klikiem w czacie)
    private static boolean popupOpen = false;
    private static int popupX, popupY;
    private static final int POPUP_W = 90;

    @Override
    public void onInitializeClient() {
        HudConfig.load();

        // Rysowanie HUD
        HudRenderCallback.EVENT.register((ctx, tickCounter) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.options.hudHidden && mc.currentScreen == null) return;
            renderHud(ctx, mc);
        });

        // Prawy klik w czacie -> popup z FPS / MS / Kordy
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (!(screen instanceof ChatScreen)) return;
            popupOpen = false;

            ScreenEvents.afterRender(screen).register((s, ctx, mx, my, delta) -> {
                if (popupOpen) renderPopup(ctx, client, mx, my);
            });

            ScreenMouseEvents.allowMouseClick(screen).register((s, mx, my, button) -> {
                if (button == 1) { // prawy przycisk
                    popupOpen = true;
                    popupX = (int) mx;
                    popupY = (int) my;
                    return false; // nie przekazuj dalej
                }
                if (popupOpen && button == 0) {
                    int idx = hit(mx, my);
                    if (idx >= 0) {
                        HudElement e = HudElement.values()[idx];
                        e.enabled = !e.enabled;
                        HudConfig.save();
                        return false; // popup zostaje, mozna zaznaczyc kilka
                    }
                    popupOpen = false; // klik poza popupem zamyka go
                }
                return true;
            });
        });
    }

    private static int hit(double mx, double my) {
        int n = HudElement.values().length;
        if (mx < popupX || mx > popupX + POPUP_W) return -1;
        if (my < popupY || my > popupY + n * LINE + 2) return -1;
        int idx = (int) ((my - popupY - 1) / LINE);
        return (idx >= 0 && idx < n) ? idx : -1;
    }

    private static void renderHud(DrawContext ctx, MinecraftClient mc) {
        TextRenderer tr = mc.textRenderer;
        int y = 4;
        for (HudElement e : HudElement.values()) {
            if (!e.enabled) continue;
            String t = e.text(mc);
            int w = tr.getWidth(t);
            ctx.fill(4, y, 4 + w + PAD * 2, y + 11 + 2, 0x90000000);
            ctx.drawText(tr, t, 4 + PAD, y + 3, 0xFFFFFFFF, true);
            y += 15;
        }
    }

    private static void renderPopup(DrawContext ctx, MinecraftClient mc, int mx, int my) {
        TextRenderer tr = mc.textRenderer;
        HudElement[] all = HudElement.values();
        ctx.fill(popupX, popupY, popupX + POPUP_W, popupY + all.length * LINE + 2, 0xE0101010);
        int hover = hit(mx, my);
        for (int i = 0; i < all.length; i++) {
            int y = popupY + 1 + i * LINE;
            if (i == hover) ctx.fill(popupX + 1, y, popupX + POPUP_W - 1, y + LINE, 0x60FFFFFF);
            HudElement e = all[i];
            ctx.drawText(tr, e.label, popupX + 5, y + 2, 0xFFFFFFFF, false);
            String st = e.enabled ? "ON" : "OFF";
            int col = e.enabled ? 0xFF55FF55 : 0xFFFF5555;
            ctx.drawText(tr, st, popupX + POPUP_W - 5 - tr.getWidth(st), y + 2, col, false);
        }
    }
}
