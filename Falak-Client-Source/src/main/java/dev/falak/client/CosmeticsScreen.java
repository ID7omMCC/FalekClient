package dev.falak.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class CosmeticsScreen extends Screen {
    private final Screen parent;
    private Doll doll;

    public CosmeticsScreen(Screen parent) {
        super(Component.literal("Cosmetics"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        if (doll == null) doll = new Doll();
        doll.place(width / 2 - 120, height / 2 + 10, Math.min(3.5F, height / 75.0F), width, height);

        int left = width / 2 - 55;
        int top = height / 2 - 60;
        int i = 0;
        for (Models.Cosmetic cosmetic : Models.ALL) {
            toggle(cosmetic.name(), cosmetic.key(), left + (i % 2) * 112, top + (i / 2) * 24);
            i++;
        }
        toggle("Falak Cape", "cape", left + (i % 2) * 112, top + (i / 2) * 24);
        i++;
        toggle("Star Aura", "aura", left + (i % 2) * 112, top + (i / 2) * 24);

        addRenderableWidget(Button.builder(Component.literal("Emotes"), b -> minecraft.setScreen(new EmoteScreen(this)))
                .bounds(left, top + 128, 108, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Back"), b -> onClose())
                .bounds(left + 112, top + 128, 108, 20).build());
    }

    private void toggle(String name, String key, int x, int y) {
        addRenderableWidget(Button.builder(label(name, key), b -> {
            Config.set(key, String.valueOf(!Config.on(key)));
            Config.save();
            b.setMessage(label(name, key));
        }).bounds(x, y, 108, 20).build());
    }

    private static Component label(String name, String key) {
        return Component.literal((Config.on(key) ? "\u00A7a" : "\u00A77") + name);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        if (minecraft.level == null) Sky.draw(g, width, height);
        else g.fill(0, 0, width, height, 0xB00B0820);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, "\u00A7lCOSMETICS", width / 2, height / 2 - 90, 0xFFB9A5FF);
        g.drawCenteredString(font, "Green = wearing. Drag your character!", width / 2, height / 2 - 76, 0xFFFFE9A8);
        doll.render(g, mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (super.mouseClicked(event, doubleClick)) return true;
        return event.button() == 0 && doll.grab(event.x(), event.y());
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        doll.release();
        return super.mouseReleased(event);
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
