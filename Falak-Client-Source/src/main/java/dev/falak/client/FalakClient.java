package dev.falak.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import org.lwjgl.glfw.GLFW;

public class FalakClient implements ClientModInitializer {
    public static KeyMapping menuKey;

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("falak", path);
    }

    @Override
    public void onInitializeClient() {
        Config.load();

        menuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.falak.menu",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyMapping.Category.register(id("main"))));

        FabricLoader.getInstance().getModContainer("falak").ifPresent(mod ->
                ResourceManagerHelper.registerBuiltinResourcePack(
                        id("falak_night"), mod,
                        Component.literal("Falak Night"),
                        ResourcePackActivationType.DEFAULT_ENABLED));

        KeyMapping emoteKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.falak.emotes", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_B, menuKey.getCategory()));
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
            if (renderer instanceof AvatarRenderer<?> avatar) helper.register(new CosmeticLayer(avatar));
        });

        HudElementRegistry.addLast(id("hud"), Hud::render);
        Spotify.start();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.consumeClick()) {
                if (client.screen == null) client.setScreen(new MenuScreen(null));
            }
            if (Config.on("custom_menu") && client.screen != null
                    && client.screen.getClass() == TitleScreen.class) {
                client.setScreen(new FalakTitleScreen());
            }
            if (Config.on("toggle_sprint") && client.player != null && client.screen == null) {
                client.options.keySprint.setDown(true);
            }
            if (client.player != null) nightVision(client.player);
            Cosmetics.tick(client);
            while (emoteKey.consumeClick()) {
                if (client.screen == null) client.setScreen(new EmoteScreen(null));
            }
            Emotes.tick(client);
        });
    }

    /** Client-side night vision. A real potion effect is never touched. */
    private static void nightVision(LocalPlayer player) {
        MobEffectInstance current = player.getEffect(MobEffects.NIGHT_VISION);
        if (Config.on("night_vision")) {
            if (current == null) {
                player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, -1, 0, false, false, false));
            }
        } else if (current != null && current.isInfiniteDuration() && !current.isVisible()) {
            player.removeEffect(MobEffects.NIGHT_VISION);
        }
    }
}
