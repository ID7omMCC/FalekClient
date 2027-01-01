package dev.falak.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

public class CosmeticsScreen extends Screen {
    private final Screen parent;

    public CosmeticsScreen(Screen parent) {
        super(Component.literal("Cosmetics"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int x = width / 2 - 100;
        int y = height / 2 - 50;
        toggle("Falak Cape", "cape", x, y);
        toggle("Halo", "halo", x, y + 24);
        toggle("Wings", "wings", x, y + 48);
        toggle("Star Aura", "aura", x, y + 72);
        addRenderableWidget(Button.builder(Component.literal("Back"), b -> onClose())
                .bounds(x, y + 108, 200, 20).build());
    }

    private void toggle(String name, String key, int x, int y) {
        addRenderableWidget(Button.builder(label(name, key), b -> {
            Config.set(key, String.valueOf(!Config.on(key)));
            Config.save();
            b.setMessage(label(name, key));
        }).bounds(x, y, 200, 20).build());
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
        g.drawCenteredString(font, "\u00A7lCOSMETICS", width / 2, height / 2 - 82, 0xFFB9A5FF);
        g.drawCenteredString(font, "Press F5 to see them. Only you can see them.",
                width / 2, height / 2 - 68, 0xFFFFE9A8);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (FalakClient.menuKey.matches(event)) {
            minecraft.setScreen(null);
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
