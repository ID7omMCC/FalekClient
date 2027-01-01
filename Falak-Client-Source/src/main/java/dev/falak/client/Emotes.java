package dev.falak.client;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;

/** Emotes. Only you see them on your player. */
public final class Emotes {
    public enum Emote { NONE, WAVE, DANCE, DAB, CLAP, CHEER }

    /** Limb angles in radians. x swings forward or back, z swings out to the side. */
    public static final class Pose {
        public float headX, headZ;
        public float rightArmX, rightArmZ, leftArmX, leftArmZ;
        public float rightLegX, rightLegZ, leftLegX, leftLegZ;
    }

    private static Emote current = Emote.NONE;
    private static CameraType before;

    public static Emote current() {
        return current;
    }

    public static void play(Emote emote) {
        Minecraft mc = Minecraft.getInstance();
        if (emote == Emote.NONE) {
            stop();
            return;
        }
        current = emote;
        if (mc.player != null && before == null) {
            before = mc.options.getCameraType();
            mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
        }
    }

    public static void stop() {
        current = Emote.NONE;
        if (before != null) {
            Minecraft.getInstance().options.setCameraType(before);
            before = null;
        }
    }

    public static void tick(Minecraft mc) {
        if (current == Emote.NONE || mc.player == null) return;
        // walking, jumping or attacking ends the emote
        if (mc.screen == null && (mc.options.keyUp.isDown() || mc.options.keyDown.isDown()
                || mc.options.keyLeft.isDown() || mc.options.keyRight.isDown()
                || mc.options.keyJump.isDown() || mc.options.keyAttack.isDown())) {
            stop();
        }
    }

    public static Pose pose(float time) {
        Pose p = new Pose();
        float s = (float) Math.sin(time * 8);
        switch (current) {
            case WAVE -> {
                p.rightArmZ = 2.5F + (float) Math.sin(time * 10) * 0.45F;
                p.headZ = 0.12F;
            }
            case DANCE -> {
                p.rightArmZ = 1.6F + s * 1.0F;
                p.leftArmZ = -1.6F + s * 1.0F;
                p.rightLegX = s * 0.6F;
                p.leftLegX = -s * 0.6F;
                p.headZ = s * 0.25F;
            }
            case DAB -> {
                p.rightArmX = -1.9F;
                p.rightArmZ = -0.9F;
                p.leftArmZ = -2.0F;
                p.headX = 0.5F;
                p.headZ = -0.3F;
            }
            case CLAP -> {
                float open = Math.abs((float) Math.sin(time * 9)) * 0.45F;
                p.rightArmX = -1.4F;
                p.leftArmX = -1.4F;
                p.rightArmZ = -0.5F + open;
                p.leftArmZ = 0.5F - open;
            }
            case CHEER -> {
                p.rightArmZ = 2.7F + s * 0.25F;
                p.leftArmZ = -2.7F - s * 0.25F;
                p.headX = -0.35F;
            }
            default -> {
            }
        }
        return p;
    }
}
