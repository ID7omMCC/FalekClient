package dev.falak.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Replaces the vanilla main menu. */
public class FalakTitleScreen extends Screen {
    private Doll doll;

    public FalakTitleScreen() {
        super(Component.literal("Falak Client"));
    }

    @Override
    protected void init() {
        if (doll == null) doll = new Doll();
        int dollX = Math.max(48, (width / 2 - 100) / 2);
        float scale = Math.min(3.0F, height / 80.0F);
        doll.place(dollX, height / 2 + 5, scale, width, height);
        int under = (int) (height / 2 + 5 + 19 * scale) + 6;
        addRenderableWidget(Button.builder(Component.literal("Cosmetics"),
                b -> minecraft.setScreen(new CosmeticsScreen(this))).bounds(dollX - 40, under, 80, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Emotes"),
                b -> minecraft.setScreen(new EmoteScreen(this))).bounds(dollX - 40, under + 23, 80, 20).build());

        int y = height / 2 - 30;
        button("Singleplayer", y, () -> minecraft.setScreen(new SelectWorldScreen(this)));
        button("Multiplayer", y + 24, () -> minecraft.setScreen(new JoinMultiplayerScreen(this)));
        button("Falak Menu", y + 48, () -> minecraft.setScreen(new MenuScreen(this)));
        button("Options", y + 72, () -> minecraft.setScreen(new OptionsScreen(this, minecraft.options)));
        button("Quit Game", y + 96, minecraft::stop);
    }

    private void button(String label, int y, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(label), b -> action.run())
                .bounds(width / 2 - 100, y, 200, 20).build());
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        Sky.draw(g, width, height);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.pose().pushMatrix();
        g.pose().scale(4.0F, 4.0F);
        g.drawCenteredString(font, "\u00A7lFALAK", width / 8, (height / 2 - 85) / 4, 0xFFB9A5FF);
        g.pose().popMatrix();
        g.drawCenteredString(font, "1.21.11  |  press Right Shift for the menu",
                width / 2, height / 2 - 46, 0xFFFFE9A8);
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
            minecraft.setScreen(new MenuScreen(this));
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}
