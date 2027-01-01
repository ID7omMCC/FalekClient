package dev.falak.client;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public final class Hud {
    public static void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;

        int y = 6;
        if (Config.on("fps_hud")) y = line(g, mc, "FPS " + mc.getFps(), y);
        if (Config.on("coords_hud")) {
            y = line(g, mc, "XYZ " + mc.player.getBlockX() + " " + mc.player.getBlockY()
                    + " " + mc.player.getBlockZ(), y);
        }
        if (Config.on("spotify_hud")) {
            y = line(g, mc, mc.font.plainSubstrByWidth("\u266B " + Spotify.track(), 180), y);
        }
        if (Config.on("keys_hud")) {
            key(g, mc, mc.options.keyUp, "W", 28, y);
            key(g, mc, mc.options.keyLeft, "A", 6, y + 22);
            key(g, mc, mc.options.keyDown, "S", 28, y + 22);
            key(g, mc, mc.options.keyRight, "D", 50, y + 22);
        }
    }

    private static int line(GuiGraphics g, Minecraft mc, String text, int y) {
        g.fill(6, y, 14 + mc.font.width(text), y + 13, 0xA0100C24);
        g.fill(6, y, 8, y + 13, 0xFF8B6CFF);
        g.drawString(mc.font, text, 11, y + 3, 0xFFFFFFFF);
        return y + 15;
    }

    private static void key(GuiGraphics g, Minecraft mc, KeyMapping key, String label, int x, int y) {
        g.fill(x, y, x + 20, y + 20, key.isDown() ? 0xE08B6CFF : 0xA0100C24);
        g.drawCenteredString(mc.font, label, x + 10, y + 6, 0xFFFFFFFF);
    }
}
