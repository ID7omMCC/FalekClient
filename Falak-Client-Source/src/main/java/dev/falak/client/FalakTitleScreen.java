package dev.falak.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

/** Replaces the vanilla main menu. */
public class FalakTitleScreen extends Screen {
    public FalakTitleScreen() {
        super(Component.literal("Falak Client"));
    }

    @Override
    protected void init() {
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
