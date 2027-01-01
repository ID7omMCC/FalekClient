package dev.falak.client;

import java.util.ArrayList;
import java.util.List;

/**
 * The 3D cosmetics, built from boxes. Units are skin pixels: x is sideways, y goes DOWN,
 * negative z is the front. Head items are measured from the neck, body items from the shoulders.
 */
public final class Models {
    public record Box(float x1, float y1, float z1, float x2, float y2, float z2, int color, boolean glow) {}

    public record Cosmetic(String key, String name, boolean onHead) {}

    public static final List<Cosmetic> ALL = List.of(
            new Cosmetic("crown", "Crown", true),
            new Cosmetic("tophat", "Top Hat", true),
            new Cosmetic("horns", "Horns", true),
            new Cosmetic("halo", "Halo", true),
            new Cosmetic("wings", "Wings", false),
            new Cosmetic("backpack", "Backpack", false),
            new Cosmetic("stars", "Orbit Stars", false));

    /** "time" is in seconds and drives the animations. "party" is true while an emote plays. */
    public static List<Box> boxes(String key, float time, boolean party) {
        List<Box> out = new ArrayList<>();
        switch (key) {
            case "crown" -> crown(out, time, party);
            case "tophat" -> topHat(out, time, party);
            case "horns" -> horns(out, time);
            case "halo" -> halo(out, time, party);
            case "wings" -> wings(out, time, party);
            case "backpack" -> backpack(out, time, party);
            case "stars" -> stars(out, time, party);
            default -> {
            }
        }
        return out;
    }

    private static void crown(List<Box> out, float time, boolean party) {
        float hop = party ? -Math.abs((float) Math.sin(time * 9)) * 0.9F : 0;
        int gold = 0xFFF5B820, shine = 0xFFFFE27A, velvet = 0xFF8E1B3C;
        add(out, -3.4F, -9.6F + hop, -3.4F, 3.4F, -8.2F + hop, 3.4F, velvet);
        for (int side = -1; side <= 1; side += 2) {
            box(out, -4.5F, -9.4F + hop, side * 3.6F, 4.5F, -8.2F + hop, side * 4.6F, gold, false);
            box(out, -4.5F, -10.2F + hop, side * 3.6F, 4.5F, -9.4F + hop, side * 4.6F, shine, false);
            box(out, side * 3.6F, -9.4F + hop, -3.6F, side * 4.6F, -8.2F + hop, 3.6F, gold, false);
            box(out, side * 3.6F, -10.2F + hop, -3.6F, side * 4.6F, -9.4F + hop, 3.6F, shine, false);
        }
        float[] xs = {-4.4F, -2.3F, -0.5F, 1.4F, 3.4F};
        float[] tall = {2.4F, 1.4F, 3.4F, 1.4F, 2.4F};
        for (int i = 0; i < 5; i++) {
            add(out, xs[i], -10.2F - tall[i] + hop, -4.6F, xs[i] + 1, -10.2F + hop, -3.6F, gold);
            add(out, xs[i], -10.2F - tall[i] + hop, 3.6F, xs[i] + 1, -10.2F + hop, 4.6F, gold);
            box(out, xs[i], -11.0F - tall[i] + hop, -4.6F, xs[i] + 1, -10.2F - tall[i] + hop, -3.6F, shine, true);
        }
        add(out, -0.7F, -10.0F + hop, -5.0F, 0.7F, -8.6F + hop, -4.6F, 0xFFFF2E63);
        add(out, -3.2F, -9.8F + hop, -4.9F, -2.2F, -8.8F + hop, -4.6F, 0xFF2EC5FF);
        add(out, 2.2F, -9.8F + hop, -4.9F, 3.2F, -8.8F + hop, -4.6F, 0xFF3DFF9A);
    }

    private static void topHat(List<Box> out, float time, boolean party) {
        float hop = party ? -Math.abs((float) Math.sin(time * 8)) * 1.4F : 0;
        add(out, -5.8F, -9.0F + hop, -5.8F, 5.8F, -8.2F + hop, 5.8F, 0xFF17112A);
        add(out, -6.0F, -9.4F + hop, -6.0F, 6.0F, -9.0F + hop, 6.0F, 0xFF3A2C66);
        add(out, -3.5F, -15.5F + hop, -3.5F, 3.5F, -9.4F + hop, 3.5F, 0xFF221A3E);
        add(out, -3.9F, -16.2F + hop, -3.9F, 3.9F, -15.5F + hop, 3.9F, 0xFF3A2C66);
        add(out, -3.7F, -11.4F + hop, -3.7F, 3.7F, -9.6F + hop, 3.7F, 0xFF8B6CFF);
        add(out, -1.0F, -11.6F + hop, -4.1F, 1.0F, -9.4F + hop, -3.7F, 0xFFFFD34D);
        add(out, -0.4F, -11.0F + hop, -4.3F, 0.4F, -10.0F + hop, -4.1F, 0xFF221A3E);
        float sway = (float) Math.sin(time * 3) * 0.6F;
        for (int i = 0; i < 5; i++) {
            float x = 3.7F + i * 0.25F + sway * i / 4.0F;
            add(out, x, -12.2F - i * 1.2F + hop, -0.5F, x + 1.1F - i * 0.12F, -11.0F - i * 1.2F + hop, 0.5F,
                    i < 2 ? 0xFF2EC5B0 : 0xFF7DF5D8);
        }
    }

    private static void horns(List<Box> out, float time) {
        int[] colors = {0xFF35101F, 0xFF5C1830, 0xFF8E2245, 0xFFC93458, 0xFFFF6A7E, 0xFFFFC2A8};
        float[][] path = {{2.2F, -9.2F, 2.4F}, {3.2F, -10.6F, 2.1F}, {4.3F, -11.8F, 1.8F},
                {5.0F, -13.2F, 1.4F}, {4.9F, -14.6F, 1.1F}, {4.2F, -15.7F, 0.8F}};
        float pulse = (float) Math.sin(time * 5) * 0.5F + 0.5F;
        for (int side = -1; side <= 1; side += 2) {
            for (int i = 0; i < path.length; i++) {
                float[] p = path[i];
                float half = p[2] / 2;
                box(out, side * (p[0] - half), p[1] - half, -1.5F - half, side * (p[0] + half), p[1] + half,
                        -1.5F + half, colors[i], i == 5 && pulse > 0.5F);
            }
        }
    }

    private static void halo(List<Box> out, float time, boolean party) {
        float bob = (float) Math.sin(time * 2.5F) * 0.6F;
        float speed = party ? 4.0F : 1.2F;
        for (int i = 0; i < 28; i++) {
            double a = i * Math.PI / 14 + time * speed;
            float x = (float) Math.cos(a) * 4.8F, z = (float) Math.sin(a) * 4.8F;
            int color = i % 7 == 0 ? 0xFFFFFFFF : (i % 2 == 0 ? 0xFFFFE27A : 0xFFFFC83D);
            box(out, x - 0.6F, -12.8F + bob, z - 0.6F, x + 0.6F, -11.9F + bob, z + 0.6F, color, true);
        }
        for (int i = 0; i < 4; i++) {
            double a = -time * speed * 1.6 + i * Math.PI / 2;
            float x = (float) Math.cos(a) * 6.8F, z = (float) Math.sin(a) * 6.8F;
            float y = -12.4F + bob + (float) Math.sin(time * 4 + i) * 1.2F;
            box(out, x - 0.35F, y - 0.9F, z - 0.35F, x + 0.35F, y + 0.9F, z + 0.35F, 0xFFFFF6C8, true);
            box(out, x - 0.9F, y - 0.35F, z - 0.35F, x + 0.9F, y + 0.35F, z + 0.35F, 0xFFFFF6C8, true);
        }
    }

    private static void wings(List<Box> out, float time, boolean party) {
        float speed = party ? 8.0F : 3.2F;
        for (int side = -1; side <= 1; side += 2) {
            for (int i = 0; i < 11; i++) {
                float part = i / 10.0F;
                // the tips lag behind the shoulders, so the flap rolls outwards
                float flap = (float) Math.sin(time * speed - part * 1.6F);
                float near = side * (1.2F + i * 1.5F), far = near + side * 1.5F;
                float arch = (float) Math.sin(part * Math.PI * 0.72) * 8.5F + flap * part * 5.0F;
                float z = 2.6F + i * 0.35F + (flap + 1) * part * 2.2F;
                float top = 1.5F - arch;
                box(out, near, top - 0.8F, z - 0.3F, far, top + 0.4F, z + 1.0F, 0xFFFFD86B, false); // bone
                box(out, near, top + 0.4F, z, far, top + 2.6F, z + 0.8F, 0xFFF1ECFF, false);
                float mid = 4.6F + (i % 2) * 0.8F + part * 1.5F;
                box(out, near, top + 2.6F, z + 0.1F, far, top + mid, z + 0.7F, 0xFFA98BFF, false);
                float tip = mid + 2.0F + (i % 2) * 1.8F + part * 3.0F;
                box(out, near + side * 0.2F, top + mid, z + 0.2F, far - side * 0.2F, top + tip, z + 0.6F,
                        0xFF6A46D6, false);
                box(out, near + side * 0.45F, top + tip, z + 0.25F, far - side * 0.45F, top + tip + 1.4F, z + 0.55F,
                        0xFF3FD0E8, true);
            }
        }
    }

    private static void backpack(List<Box> out, float time, boolean party) {
        add(out, -3.8F, 1.2F, 2.1F, 3.8F, 10.5F, 5.2F, 0xFF4E33A6);
        add(out, -3.8F, 1.2F, 2.1F, 3.8F, 3.8F, 5.6F, 0xFF7B5CE0);
        add(out, -2.8F, 5.6F, 5.2F, 2.8F, 9.6F, 6.4F, 0xFF6B4BC9);
        add(out, -2.8F, 5.6F, 5.2F, 2.8F, 6.4F, 6.6F, 0xFFFFC83D);
        add(out, -0.6F, 3.0F, 5.6F, 0.6F, 4.4F, 6.0F, 0xFFFFE27A);
        add(out, -4.6F, -0.8F, 2.6F, 4.6F, 1.2F, 4.8F, 0xFF2EA89A); // bedroll
        add(out, -2.6F, -1.0F, 2.5F, -1.8F, 1.4F, 4.9F, 0xFF17112A);
        add(out, 1.8F, -1.0F, 2.5F, 2.6F, 1.4F, 4.9F, 0xFF17112A);
        float swing = (float) Math.sin(time * (party ? 9 : 2.5F)) * (party ? 1.6F : 0.4F);
        add(out, 3.8F, 5.0F, 3.4F, 4.2F, 7.0F, 3.8F, 0xFFCCCCDD);
        box(out, 3.4F + swing, 7.0F, 3.0F, 4.8F + swing, 8.4F, 4.2F, 0xFFFFE27A, true); // lucky charm
    }

    private static void stars(List<Box> out, float time, boolean party) {
        int[] colors = {0xFFFFF1A8, 0xFF9CF3FF, 0xFFFFA8E8, 0xFFC7B2FF, 0xFFFFFFFF};
        float speed = party ? 4.0F : 1.6F;
        for (int i = 0; i < 5; i++) {
            float twinkle = 1.0F + (float) Math.sin(time * 6 + i * 1.7F) * 0.35F;
            for (int trail = 0; trail < 3; trail++) {
                double a = time * speed + i * Math.PI * 2 / 5 - trail * 0.17;
                float x = (float) Math.cos(a) * 12, z = (float) Math.sin(a) * 12;
                float y = 6 + (float) Math.sin(time * 2.4F + i * 1.3F - trail * 0.2F) * 6;
                if (trail == 0) {
                    float r = 1.6F * twinkle;
                    box(out, x - r, y - 0.35F, z - 0.35F, x + r, y + 0.35F, z + 0.35F, colors[i], true);
                    box(out, x - 0.35F, y - r, z - 0.35F, x + 0.35F, y + r, z + 0.35F, colors[i], true);
                    box(out, x - 0.7F, y - 0.7F, z - 0.4F, x + 0.7F, y + 0.7F, z + 0.4F, 0xFFFFFFFF, true);
                } else {
                    float r = 0.6F / trail;
                    box(out, x - r, y - r, z - r, x + r, y + r, z + r, colors[i], true);
                }
            }
        }
    }

    private static void add(List<Box> out, float x1, float y1, float z1, float x2, float y2, float z2, int color) {
        box(out, x1, y1, z1, x2, y2, z2, color, false);
    }

    private static void box(List<Box> out, float x1, float y1, float z1, float x2, float y2, float z2,
                            int color, boolean glow) {
        out.add(new Box(Math.min(x1, x2), Math.min(y1, y2), Math.min(z1, z2),
                Math.max(x1, x2), Math.max(y1, y2), Math.max(z1, z2), color, glow));
    }

    public static float time() {
        return (System.currentTimeMillis() % 3_600_000L) / 1000.0F;
    }
}
