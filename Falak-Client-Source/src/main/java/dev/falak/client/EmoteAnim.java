package dev.falak.client;

/** Hand-made emote animations: poses at set times, smoothly blended. */
public final class EmoteAnim {
    /** Limb angles in radians. x swings forward or back, z swings out to the side. */
    public static final class Pose {
        public float headX, headY, headZ;
        public float rightArmX, rightArmZ, leftArmX, leftArmZ;
        public float rightLegX, rightLegZ, leftLegX, leftLegZ;
        /** Whole body: pixels off the ground, turn, and side lean. */
        public float lift, spin, lean;
    }

    /** "seconds" is how long the emote has been playing. */
    public static Pose sample(String name, float seconds) {
        Pose pose = new Pose();
        float[][] keys = keys(name);
        if (keys == null) return pose;
        float t = seconds % keys[keys.length - 1][0];
        int next = 1;
        while (next < keys.length - 1 && keys[next][0] < t) next++;
        float[] a = keys[next - 1], b = keys[next];
        float k = Math.max(0, Math.min(1, (t - a[0]) / (b[0] - a[0])));
        k = k * k * (3 - 2 * k); // ease in and out
        float[] v = new float[15];
        float blend = Math.min(1, seconds / 0.2F); // soft start from standing
        for (int i = 1; i < 15; i++) {
            float to = b[i];
            v[i] = (a[i] + (to - a[i]) * k) * blend;
        }
        pose.headX = v[1];
        pose.headY = v[2];
        pose.headZ = v[3];
        pose.rightArmX = v[4];
        pose.rightArmZ = v[5];
        pose.leftArmX = v[6];
        pose.leftArmZ = v[7];
        pose.rightLegX = v[8];
        pose.rightLegZ = v[9];
        pose.leftLegX = v[10];
        pose.leftLegZ = v[11];
        pose.lift = v[12];
        pose.spin = v[13];
        pose.lean = v[14];
        return pose;
    }

    // time, head x y z, right arm x z, left arm x z, right leg x z, left leg x z, lift, spin, lean
    private static float[][] keys(String name) {
        return switch (name) {
            case "WAVE" -> new float[][] {
                    {0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F},
                    {0.18F, 0F, 0F, -0.05F, 0F, -0.2F, 0F, 0F, 0F, 0F, 0F, 0F, -0.6F, 0F, 0F},
                    {0.45F, 0F, 0.2F, 0.15F, 0F, 2.85F, 0F, -0.15F, 0F, 0F, 0F, 0F, 0.8F, 0F, 0.06F},
                    {0.65F, 0F, 0.2F, 0.15F, 0F, 2.1F, 0F, -0.15F, 0F, 0F, 0F, 0F, 0F, 0F, 0.06F},
                    {0.85F, 0F, 0.3F, 0.15F, 0F, 2.9F, 0F, -0.15F, 0F, 0F, 0F, 0F, 0.5F, 0F, 0.06F},
                    {1.05F, 0F, 0.2F, 0.15F, 0F, 2.1F, 0F, -0.15F, 0F, 0F, 0F, 0F, 0F, 0F, 0.06F},
                    {1.25F, 0F, 0.3F, 0.15F, 0F, 2.9F, 0F, -0.15F, 0F, 0F, 0F, 0F, 0.5F, 0F, 0.06F},
                    {1.45F, 0F, 0.2F, 0.15F, 0F, 2.1F, 0F, -0.15F, 0F, 0F, 0F, 0F, 0F, 0F, 0.06F},
                    {1.7F, 0F, 0.2F, 0.15F, 0F, 2.6F, 0F, -0.15F, 0F, 0F, 0F, 0F, 0F, 0F, 0.06F},
                    {2.2F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F}
            };
            case "DANCE" -> new float[][] {
                    {0F, 0F, 0.3F, 0.25F, -0.3F, 2.4F, -0.3F, -0.5F, 0F, 0.28F, 0F, 0F, 1.6F, 0F, 0.12F},
                    {0.2F, 0.2F, 0F, 0F, -1F, 1.1F, -1F, -1.1F, 0.25F, 0F, -0.25F, 0F, -0.8F, 0F, 0F},
                    {0.4F, 0F, -0.3F, -0.25F, -0.3F, 0.5F, -0.3F, -2.4F, 0F, 0F, 0F, -0.28F, 1.6F, 0F, -0.12F},
                    {0.6F, 0.2F, 0F, 0F, -1F, 1.1F, -1F, -1.1F, -0.25F, 0F, 0.25F, 0F, -0.8F, 0F, 0F},
                    {0.8F, 0F, 0.3F, 0.25F, -0.3F, 2.4F, -0.3F, -0.5F, 0F, 0.28F, 0F, 0F, 1.6F, 0F, 0.12F},
                    {1F, 0.2F, 0F, 0F, -1F, 1.1F, -1F, -1.1F, 0.25F, 0F, -0.25F, 0F, -0.8F, 0F, 0F},
                    {1.2F, 0F, -0.3F, -0.25F, -0.3F, 0.5F, -0.3F, -2.4F, 0F, 0F, 0F, -0.28F, 1.6F, 0F, -0.12F},
                    {1.4F, 0.2F, 0F, 0F, -1F, 1.1F, -1F, -1.1F, -0.25F, 0F, 0.25F, 0F, -0.8F, 0F, 0F},
                    {1.6F, 0F, 0.3F, 0.25F, -0.3F, 2.4F, -0.3F, -0.5F, 0F, 0.28F, 0F, 0F, 1.6F, 0F, 0.12F},
                    {1.8F, 0.2F, 0F, 0F, -1F, 1.1F, -1F, -1.1F, 0.25F, 0F, -0.25F, 0F, -0.8F, 0F, 0F},
                    {2F, 0F, -0.3F, -0.25F, -0.3F, 0.5F, -0.3F, -2.4F, 0F, 0F, 0F, -0.28F, 1.6F, 0F, -0.12F},
                    {2.2F, 0.2F, 0F, 0F, -1F, 1.1F, -1F, -1.1F, -0.25F, 0F, 0.25F, 0F, -0.8F, 0F, 0F},
                    {2.4F, 0F, 0F, 0F, 0F, 1.7F, 0F, -1.7F, 0F, 0F, 0F, 0F, 2.5F, 0F, 0F},
                    {2.8F, 0F, 0F, 0F, 0F, 1.5F, 0F, -1.5F, 0F, 0F, 0F, 0F, 1F, 3.142F, 0F},
                    {3.2F, -0.2F, 0F, 0F, 0F, 2.8F, 0F, -2.8F, 0F, 0F, 0F, 0F, 3F, 6.283F, 0F},
                    {3.5F, 0.25F, 0F, 0F, -1.2F, 0F, -1.2F, 0F, 0F, 0F, 0F, 0F, -1F, 6.283F, 0F},
                    {3.8F, 0F, 0.3F, 0.25F, -0.3F, 2.4F, -0.3F, -0.5F, 0F, 0.28F, 0F, 0F, 1.6F, 6.283F, 0.12F}
            };
            case "DAB" -> new float[][] {
                    {0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F},
                    {0.22F, -0.2F, 0F, 0F, -0.7F, 0.5F, -0.7F, -0.5F, 0F, 0F, 0F, 0F, 1.4F, 0F, 0.1F},
                    {0.36F, 0.7F, -0.35F, -0.3F, -1.9F, -0.95F, -0.25F, -2.35F, 0F, 0.18F, 0F, -0.1F, -1.2F, 0F, -0.18F},
                    {0.52F, 0.55F, -0.35F, -0.3F, -1.9F, -0.95F, -0.25F, -2.05F, 0F, 0.18F, 0F, -0.1F, 0F, 0F, -0.18F},
                    {1.3F, 0.55F, -0.35F, -0.3F, -1.9F, -0.95F, -0.25F, -2.05F, 0F, 0.18F, 0F, -0.1F, 0.4F, 0F, -0.18F},
                    {1.45F, 0.55F, -0.35F, -0.3F, -1.9F, -0.95F, -0.25F, -2.05F, 0F, 0.18F, 0F, -0.1F, 0F, 0F, -0.18F},
                    {1.9F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F},
                    {2.3F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F}
            };
            case "CLAP" -> new float[][] {
                    {0F, -0.08F, 0F, 0.12F, -1.45F, 0.1F, -1.45F, -0.1F, 0F, 0F, 0F, 0F, 0F, 0F, 0F},
                    {0.14F, -0.08F, 0F, 0.12F, -1.45F, -0.45F, -1.45F, 0.45F, 0F, 0F, 0F, 0F, 0.9F, 0F, 0F},
                    {0.34F, -0.08F, 0F, 0.05F, -1.45F, 0.1F, -1.45F, -0.1F, 0F, 0F, 0F, 0F, 0F, 0F, 0F},
                    {0.5F, -0.08F, 0F, -0.12F, -1.45F, -0.5F, -1.45F, 0.5F, 0F, 0F, 0F, 0F, 0.9F, 0F, 0F},
                    {0.7F, -0.08F, 0F, -0.05F, -1.45F, 0.1F, -1.45F, -0.1F, 0F, 0F, 0F, 0F, 0F, 0F, 0F},
                    {0.8F, -0.08F, 0F, 0.12F, -1.45F, 0.1F, -1.45F, -0.1F, 0F, 0F, 0F, 0F, 0F, 0F, 0F}
            };
            case "CHEER" -> new float[][] {
                    {0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F},
                    {0.22F, 0.35F, 0F, 0F, 0.6F, 0F, 0.6F, 0F, 0F, 0.2F, 0F, -0.2F, -2.2F, 0F, 0F},
                    {0.45F, -0.45F, 0F, 0F, 0F, 2.7F, 0F, -2.7F, -0.5F, 0F, 0.3F, 0F, 5.5F, 0F, 0F},
                    {0.65F, -0.5F, 0F, 0F, 0F, 3F, 0F, -3F, 0F, 0.35F, 0F, -0.35F, 7F, 3.142F, 0F},
                    {0.88F, -0.3F, 0F, 0F, 0F, 2.6F, 0F, -2.6F, 0F, 0F, 0F, 0F, 3F, 6.283F, 0F},
                    {1.05F, 0.2F, 0F, 0F, 0F, 1.4F, 0F, -1.4F, 0F, 0.2F, 0F, -0.2F, -2F, 6.283F, 0F},
                    {1.3F, -0.3F, 0F, 0F, 0F, 2.9F, 0F, -2.5F, 0F, 0F, 0F, 0F, 0.5F, 6.283F, 0F},
                    {1.5F, -0.3F, 0F, 0F, 0F, 2.5F, 0F, -2.9F, 0F, 0F, 0F, 0F, 0F, 6.283F, 0F},
                    {1.8F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 6.283F, 0F}
            };
            case "FLOSS" -> new float[][] {
                    {0F, 0F, 0F, 0.1F, -0.45F, 0.75F, -0.45F, 0.75F, 0F, 0.12F, 0F, 0.12F, -0.3F, 0F, -0.14F},
                    {0.22F, 0F, 0F, -0.1F, -0.45F, -0.75F, -0.45F, -0.75F, 0F, -0.12F, 0F, -0.12F, -0.3F, 0F, 0.14F},
                    {0.44F, 0F, 0F, 0.1F, 0.45F, 0.75F, 0.45F, 0.75F, 0F, 0.12F, 0F, 0.12F, -0.3F, 0F, -0.14F},
                    {0.66F, 0F, 0F, -0.1F, 0.45F, -0.75F, 0.45F, -0.75F, 0F, -0.12F, 0F, -0.12F, -0.3F, 0F, 0.14F},
                    {0.88F, 0F, 0F, 0.1F, -0.45F, 0.75F, -0.45F, 0.75F, 0F, 0.12F, 0F, 0.12F, -0.3F, 0F, -0.14F}
            };
            default -> null;
        };
    }
}
