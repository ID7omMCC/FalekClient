package dev.falak.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

/** A Spotify-style player drawn by the game. Sound comes from the Spotify app. */
public class SpotifyScreen extends Screen {
    private final Screen parent;

    public SpotifyScreen(Screen parent) {
        super(Component.literal("Spotify"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int x = width / 2;
        int y = height / 2;
        button("\u23EE", x - 75, y + 48, 40, () -> Spotify.send(Spotify.Action.PREVIOUS));
        button("Play / Pause", x - 30, y + 48, 80, () -> Spotify.send(Spotify.Action.PLAY_PAUSE));
        button("\u23ED", x + 55, y + 48, 40, () -> Spotify.send(Spotify.Action.NEXT));
        button("Open Spotify app", x - 140, y + 78, 135, Spotify::open);
        button("Back", x + 5, y + 78, 135, this::onClose);
    }

    private void button(String label, int x, int y, int w, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(label), b -> action.run())
                .bounds(x, y, w, 20).build());
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        if (minecraft.level == null) Sky.draw(g, width, height);
        int x = width / 2;
        int y = height / 2;
        g.fill(x - 150, y - 105, x + 150, y + 108, 0xFF000000);
        g.fill(x - 144, y - 82, x + 144, y + 40, 0xFF181818);

        // cover art square with a music note
        g.fillGradient(x - 134, y - 72, x - 34, y + 28, 0xFF1ED760, 0xFF0B4D25);
        g.pose().pushMatrix();
        g.pose().translate(x - 84, y - 38);
        g.pose().scale(4.0F, 4.0F);
        g.drawCenteredString(font, "\u266B", 0, 0, 0xFFFFFFFF);
        g.pose().popMatrix();

        // moving bars while a song is playing
        boolean playing = !Spotify.track().equals("Spotify not playing");
        long time = System.currentTimeMillis();
        for (int i = 0; i < 12; i++) {
            int h = playing ? 4 + (int) (Math.abs(Math.sin(time / 220.0 + i * 1.7)) * 26) : 3;
            int left = x - 22 + i * 13;
            g.fill(left, y + 28 - h, left + 8, y + 28, 0xFF1ED760);
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        int x = width / 2;
        int y = height / 2;
        g.drawString(font, "\u00A7lSpotify", x - 140, y - 97, 0xFF1ED760);
        g.drawString(font, "Now playing", x - 22, y - 68, 0xFFB3B3B3);

        // "Artist - Song" goes on two lines
        String track = Spotify.track();
        String[] parts = track.split(" - ", 2);
        String song = parts.length == 2 ? parts[1] : track;
        String artist = parts.length == 2 ? parts[0] : "";
        g.drawString(font, font.plainSubstrByWidth(song, 155), x - 22, y - 50, 0xFFFFFFFF);
        g.drawString(font, font.plainSubstrByWidth(artist, 155), x - 22, y - 36, 0xFFB3B3B3);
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
