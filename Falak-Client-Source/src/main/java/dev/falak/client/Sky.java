package dev.falak.client;

import java.util.Random;
import net.minecraft.client.gui.GuiGraphics;

/** Animated starry background shared by the menus. */
public final class Sky {
    public static void draw(GuiGraphics g, int width, int height) {
        g.fillGradient(0, 0, width, height, 0xFF0B0820, 0xFF2A1B55);
        Random random = new Random(7);
        long time = System.currentTimeMillis() / 40;
        for (int i = 0; i < 140; i++) {
            int speed = 1 + random.nextInt(3);
            int x = (int) ((random.nextInt(4000) + time * speed / 4) % Math.max(1, width));
            int y = random.nextInt(Math.max(1, height));
            int size = speed == 3 ? 2 : 1;
            g.fill(x, y, x + size, y + size, speed == 3 ? 0xFFFFE9A8 : 0x90FFFFFF);
        }
    }
}
