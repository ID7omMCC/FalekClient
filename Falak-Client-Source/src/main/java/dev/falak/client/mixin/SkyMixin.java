package dev.falak.client.mixin;

import dev.falak.client.Config;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.state.SkyRenderState;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Violet-blue sky by day, deep purple with bright stars by night. Overworld only. */
@Mixin(SkyRenderer.class)
public class SkyMixin {
    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void falak$sky(ClientLevel level, float partialTick, Camera camera, SkyRenderState state, CallbackInfo info) {
        if (!Config.on("custom_sky") || level.dimension() != Level.OVERWORLD) return;

        // 0 = day, 1 = night, fading across sunset and sunrise
        float time = level.getDayTime() % 24000L;
        float night;
        if (time < 11500) night = 0;
        else if (time < 13500) night = (time - 11500) / 2000;
        else if (time < 22500) night = 1;
        else night = 1 - (time - 22500) / 1500;

        state.skyColor = falak$mix(0xFF8F7CFF, 0xFF1C0A42, night);
        state.starBrightness = Math.max(state.starBrightness, night * 0.9F);
    }

    private static int falak$mix(int a, int b, float t) {
        int r = (int) (((a >> 16) & 255) * (1 - t) + ((b >> 16) & 255) * t);
        int g = (int) (((a >> 8) & 255) * (1 - t) + ((b >> 8) & 255) * t);
        int bl = (int) ((a & 255) * (1 - t) + (b & 255) * t);
        return 0xFF000000 | (r << 16) | (g << 8) | bl;
    }
}
