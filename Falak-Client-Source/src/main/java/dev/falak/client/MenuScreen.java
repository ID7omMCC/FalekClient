package dev.falak.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

/** The Right Shift menu. */
public class MenuScreen extends Screen {
    private final Screen parent;

    public MenuScreen(Screen parent) {
        super(Component.literal("Falak Client"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int left = width / 2 - 155;
        int right = width / 2 + 5;
        int top = height / 2 - 70;

        toggle("FPS Booster", "fps_boost", left, top);
        toggle("FPS Counter", "fps_hud", right, top);
        toggle("Coordinates", "coords_hud", left, top + 24);
        toggle("Keystrokes", "keys_hud", right, top + 24);
        toggle("Toggle Sprint", "toggle_sprint", left, top + 48);
        toggle("Custom Main Menu", "custom_menu", right, top + 48);
        toggle("Spotify Display", "spotify_hud", left, top + 72);
        button("Spotify", right, top + 72, 150, () -> minecraft.setScreen(new SpotifyScreen(this)));

        toggle("Night Vision", "night_vision", left, top + 96);
        toggle("Custom Sky", "custom_sky", right, top + 96);

        addRenderableWidget(Button.builder(Component.literal(Shaders.label()), b -> {
            Shaders.toggle();
            b.setMessage(Component.literal(Shaders.label()));
        }).bounds(left, top + 120, 310, 20).build());

        button("Cosmetics", left, top + 148, 100, () -> minecraft.setScreen(new CosmeticsScreen(this)));
        button("Emotes", left + 105, top + 148, 100, () -> minecraft.setScreen(new EmoteScreen(this)));
        button("Done", left + 210, top + 148, 100, this::onClose);
    }

    private void button(String label, int x, int y, int w, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(label), b -> action.run())
                .bounds(x, y, w, 20).build());
    }

    private void toggle(String name, String key, int x, int y) {
        addRenderableWidget(Button.builder(label(name, key), b -> {
            boolean next = !Config.on(key);
            if (key.equals("fps_boost")) FpsBooster.set(next);
            Config.set(key, String.valueOf(next));
            if (key.equals("toggle_sprint") && !next) minecraft.options.keySprint.setDown(false);
            Config.save();
            b.setMessage(label(name, key));
        }).bounds(x, y, 150, 20).build());
    }

    private static Component label(String name, String key) {
        return Component.literal(name + ": " + (Config.on(key) ? "\u00A7aON" : "\u00A7cOFF"));
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        if (minecraft.level == null) Sky.draw(g, width, height);
        else g.fill(0, 0, width, height, 0xB00B0820);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, "\u00A7lFALAK CLIENT", width / 2, height / 2 - 102, 0xFFB9A5FF);
        g.drawCenteredString(font, Spotify.track(), width / 2, height / 2 - 88, 0xFF1ED760);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (FalakClient.menuKey.matches(event)) {
            onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
