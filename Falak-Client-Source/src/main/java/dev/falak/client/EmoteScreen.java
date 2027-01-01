package dev.falak.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class EmoteScreen extends Screen {
    private final Screen parent;
    private Doll doll;

    public EmoteScreen(Screen parent) {
        super(Component.literal("Emotes"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        if (doll == null) doll = new Doll();
        doll.place(width / 2 - 80, height / 2 + 10, Math.min(3.5F, height / 75.0F), width, height);

        int x = width / 2 + 10;
        int y = height / 2 - 68;
        for (Emotes.Emote emote : Emotes.Emote.values()) {
            String name = emote == Emotes.Emote.NONE ? "Stop"
                    : emote.name().charAt(0) + emote.name().substring(1).toLowerCase(java.util.Locale.ROOT);
            addRenderableWidget(Button.builder(Component.literal(name), b -> {
                Emotes.play(emote);
                // in a world, close the menu so you can watch yourself
                if (minecraft.player != null && emote != Emotes.Emote.NONE) minecraft.setScreen(null);
            }).bounds(x, y, 120, 20).build());
            y += 22;
        }
        addRenderableWidget(Button.builder(Component.literal("Back"), b -> onClose())
                .bounds(x, y + 4, 120, 20).build());
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        if (minecraft.level == null) Sky.draw(g, width, height);
        else g.fill(0, 0, width, height, 0xB00B0820);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, "\u00A7lEMOTES", width / 2, height / 2 - 82, 0xFFB9A5FF);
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
    public void onClose() {
        if (minecraft.player == null) Emotes.stop();
        minecraft.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
