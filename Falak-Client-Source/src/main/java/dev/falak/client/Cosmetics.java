package dev.falak.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;

/** Particle cosmetics. Only you can see them. */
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

        if (Config.on("halo") && ticks % 2 == 0) {
            DustParticleOptions gold = new DustParticleOptions(0xFFD966, 0.6F);
            for (int i = 0; i < 14; i++) {
                double a = Math.PI * 2 * i / 14;
                spawn(mc, gold, x + Math.cos(a) * 0.38, y + player.getBbHeight() + 0.28, z + Math.sin(a) * 0.38);
            }
        }

        if (Config.on("wings") && ticks % 3 == 0) {
            DustParticleOptions violet = new DustParticleOptions(0x8B6CFF, 0.7F);
            DustParticleOptions light = new DustParticleOptions(0xD8CCFF, 0.6F);
            double yaw = Math.toRadians(player.yBodyRot);
            double sideX = Math.cos(yaw), sideZ = Math.sin(yaw);
            double backX = Math.sin(yaw), backZ = -Math.cos(yaw);
            double flap = Math.sin(ticks / 5.0) * 0.15;
            for (int i = 1; i <= 8; i++) {
                double out = i * 0.13;
                double top = 1.25 + Math.sin(i / 8.0 * Math.PI * 0.8) * 0.55 + flap * i / 8.0;
                double depth = 0.3 + out * 0.2;
                for (int row = 0; row < 3; row++) {
                    double height = y + top - row * 0.18 * (1 - i / 12.0);
                    for (int side = -1; side <= 1; side += 2) {
                        spawn(mc, row == 0 ? light : violet,
                                x + sideX * out * side + backX * depth, height,
                                z + sideZ * out * side + backZ * depth);
                    }
                }
            }
        }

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
