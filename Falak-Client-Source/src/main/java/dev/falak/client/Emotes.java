package dev.falak.client;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;

/** Emotes. Only you see them on your player. */
public final class Emotes {
    public enum Emote { NONE, WAVE, DANCE, DAB, CLAP, CHEER, FLOSS }

    private static Emote current = Emote.NONE;
    private static CameraType before;
    private static float start;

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
        start = Models.time();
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

    public static EmoteAnim.Pose pose(float time) {
        return EmoteAnim.sample(current.name(), (time - start + 3600.0F) % 3600.0F);
    }
}
