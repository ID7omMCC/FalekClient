package dev.falak.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;

/** The particle aura. Only you can see them. */
public final class Cosmetics {
    private static int ticks;

    public static void tick(Minecraft mc) {
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null || mc.isPaused() || player.isSpectator() || player.isInvisible()) return;
        // hidden in first person so they never block your view
        if (mc.options.getCameraType().isFirstPerson()) return;
        ticks++;

        double x = player.getX();
        double y = player.getY();
        double z = player.getZ();

        if (Config.on("aura") && ticks % 2 == 0) {
            double a = ticks / 6.0;
            spawn(mc, ParticleTypes.END_ROD, x + Math.cos(a) * 0.8, y + 0.3 + (ticks % 40) / 30.0, z + Math.sin(a) * 0.8);
        }
    }

    private static void spawn(Minecraft mc, ParticleOptions particle, double x, double y, double z) {
        // the two "true" flags keep cosmetics visible when FPS Booster sets particles to minimal
        mc.level.addParticle(particle, true, true, x, y, z, 0, 0, 0);
    }
}
