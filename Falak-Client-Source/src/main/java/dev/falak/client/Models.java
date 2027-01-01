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

    /** "time" is in seconds and drives the animations. */
    public static List<Box> boxes(String key, float time) {
        List<Box> out = new ArrayList<>();
        switch (key) {
            case "crown" -> {
                int gold = 0xFFFFC83D;
                add(out, -4.5F, -10, -4.5F, 4.5F, -8.5F, -3.5F, gold);
                add(out, -4.5F, -10, 3.5F, 4.5F, -8.5F, 4.5F, gold);
                add(out, -4.5F, -10, -3.5F, -3.5F, -8.5F, 3.5F, gold);
                add(out, 3.5F, -10, -3.5F, 4.5F, -8.5F, 3.5F, gold);
                for (float x : new float[] {-4.5F, -0.5F, 3.5F}) {
                    add(out, x, -12, -4.5F, x + 1, -10, -3.5F, gold);
                    add(out, x, -12, 3.5F, x + 1, -10, 4.5F, gold);
                }
                add(out, -0.6F, -9.9F, -4.8F, 0.6F, -8.8F, -4.5F, 0xFFFF3D6E);
            }
            case "tophat" -> {
                add(out, -5.5F, -9.2F, -5.5F, 5.5F, -8.4F, 5.5F, 0xFF191329);
                add(out, -3.5F, -15, -3.5F, 3.5F, -9.2F, 3.5F, 0xFF241B3D);
                add(out, -3.7F, -10.8F, -3.7F, 3.7F, -9.4F, 3.7F, 0xFF8B6CFF);
            }
            case "horns" -> {
                for (int side = -1; side <= 1; side += 2) {
                    box(out, side * 2.5F, -10, -2, side * 4, -8, 0, 0xFF4A1530, false);
                    box(out, side * 3.3F, -12, -2, side * 4.8F, -10, -0.5F, 0xFF8E2245, false);
                    box(out, side * 4.1F, -13.6F, -1.8F, side * 5.2F, -12, -0.8F, 0xFFFF5C7A, false);
                }
            }
            case "halo" -> {
                float bob = (float) Math.sin(time * 2.5F) * 0.6F;
                for (int i = 0; i < 16; i++) {
                    double a = i * Math.PI / 8 + time;
                    float x = (float) Math.cos(a) * 4.5F;
                    float z = (float) Math.sin(a) * 4.5F;
                    box(out, x - 0.8F, -12.5F + bob, z - 0.8F, x + 0.8F, -11.5F + bob, z + 0.8F, 0xFFFFE27A, true);
                }
            }
            case "wings" -> {
                float flap = (float) Math.sin(time * 4.0F);
                for (int side = -1; side <= 1; side += 2) {
                    for (int i = 0; i < 9; i++) {
                        float near = side * (1.0F + i * 1.7F);
                        float far = near + side * 1.7F;
                        float lift = (float) Math.sin(i / 8.0 * Math.PI * 0.75) * 7.0F + flap * i * 0.35F;
                        float z = 2.6F + i * (0.45F + flap * 0.3F);
                        float top = 2.0F - lift;
                        box(out, near, top, z, far, top + 2.0F, z + 0.7F, 0xFFE2D9FF, false);
                        box(out, near, top + 2.0F, z, far, top + 5.0F, z + 0.6F, 0xFF9C7CFF, false);
                        box(out, near, top + 5.0F, z, far, top + 7.5F + (i % 2) * 2.0F, z + 0.5F, 0xFF5B3DB5, false);
                    }
                }
            }
            case "backpack" -> {
                add(out, -3.5F, 1, 2.1F, 3.5F, 10, 5.0F, 0xFF5B3DB5);
                add(out, -2.5F, 5.5F, 5.0F, 2.5F, 9, 6.0F, 0xFF8B6CFF);
                add(out, -0.5F, 2.5F, 5.0F, 0.5F, 4, 5.4F, 0xFFFFC83D);
            }
            case "stars" -> {
                for (int i = 0; i < 3; i++) {
                    double a = time * 2.0F + i * Math.PI * 2 / 3;
                    float x = (float) Math.cos(a) * 11;
                    float z = (float) Math.sin(a) * 11;
                    float y = 5 + (float) Math.sin(time * 3 + i * 2) * 3;
                    box(out, x - 1.5F, y - 0.4F, z - 0.4F, x + 1.5F, y + 0.4F, z + 0.4F, 0xFFFFF1A8, true);
                    box(out, x - 0.4F, y - 1.5F, z - 0.4F, x + 0.4F, y + 1.5F, z + 0.4F, 0xFFFFF1A8, true);
                }
            }
            default -> {
            }
        }
        return out;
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
