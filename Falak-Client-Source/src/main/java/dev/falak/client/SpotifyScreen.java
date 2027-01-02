package dev.falak.client;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/** Search, saved playlists and now playing. Sound comes from the Spotify app. */
public class SpotifyScreen extends Screen {
    private static final int ROWS = 6;
    private static final int RESULT_ROWS = 7;
    private static final Pattern LINK = Pattern.compile(
            "open\\.spotify\\.com/(?:intl-[a-z-]+/)?(playlist|album|artist|track)/([A-Za-z0-9]+)");

    private final Screen parent;
    private EditBox search;
    private String typed = "";
    private String message = "";
    private String lastTrack = "";
    private int savedScroll;
    private int resultScroll;
    /** Search results on screen, or null while the player is showing. */
    private List<SpotifyWeb.Song> results;

    public SpotifyScreen(Screen parent) {
        super(Component.literal("Spotify"));
        this.parent = parent;
    }

    private int left() {
        return width / 2 - 160;
    }

    private int top() {
        return height / 2 - 116;
    }

    @Override
    protected void init() {
        int x = left();
        int y = top();

        search = new EditBox(font, x + 66, y + 6, 190, 16, Component.literal("Search"));
        search.setMaxLength(100);
        search.setValue(typed);
        search.setHint(Component.literal("Song or artist..."));
        search.setResponder(text -> typed = text);
        addRenderableWidget(search);
        button("Search", x + 261, y + 4, 51, this::search);

        List<String> saved = saved();
        savedScroll = Math.max(0, Math.min(savedScroll, saved.size() - ROWS));
        for (int i = 0; i < ROWS && savedScroll + i < saved.size(); i++) {
            int index = savedScroll + i;
            String[] parts = saved.get(index).split("\\|", 2);
            if (parts.length != 2) continue;
            button(font.plainSubstrByWidth(parts[1], 72), x + 8, y + 42 + i * 19, 82,
                    () -> Spotify.open(parts[0]));
            button("x", x + 92, y + 42 + i * 19, 16, () -> remove(index));
        }
        button("+ Add link", x + 8, y + 160, 100, this::addFromClipboard);

        if (results == null) {
            button("\u23EE", x + 150, y + 180, 36, () -> Spotify.send(Spotify.Action.PREVIOUS));
            button("\u23EF", x + 191, y + 180, 48, () -> Spotify.send(Spotify.Action.PLAY_PAUSE));
            button("\u23ED", x + 244, y + 180, 36, () -> Spotify.send(Spotify.Action.NEXT));
        } else {
            resultScroll = Math.max(0, Math.min(resultScroll, results.size() - RESULT_ROWS));
            for (int i = 0; i < RESULT_ROWS && resultScroll + i < results.size(); i++) {
                SpotifyWeb.Song song = results.get(resultScroll + i);
                String words = song.artist() + " " + song.title();
                String uri = "spotify:search:" + SpotifyWeb.encode(words);
                button(font.plainSubstrByWidth(song.title() + " - " + song.artist(), 164),
                        x + 119, y + 30 + i * 20, 174, () -> {
                            Spotify.open(uri);
                            message = "Opened in Spotify";
                        });
                button("+", x + 295, y + 30 + i * 20, 18, () -> add(uri, song.title()));
            }
            button("Back to player", x + 119, y + 178, 194, () -> {
                results = null;
                rebuildWidgets();
            });
        }
        button("Open Spotify app", x + 8, y + 207, 150, Spotify::open);
        button("Back", x + 162, y + 207, 150, this::onClose);
    }

    private void button(String label, int x, int y, int w, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(label), b -> action.run())
                .bounds(x, y, w, w == 16 || w == 82 ? 17 : w == 174 || w == 18 ? 19 : 20).build());
    }

    private void search() {
        String text = typed.trim();
        if (text.isEmpty()) {
            message = "Type a song first";
            return;
        }
        message = "Searching...";
        SpotifyWeb.search(text, found -> {
            if (found == null) {
                message = "No internet?";
                return;
            }
            if (found.isEmpty()) {
                message = "Nothing found";
                return;
            }
            message = found.size() + " songs";
            results = found;
            resultScroll = 0;
            if (minecraft.screen == this) rebuildWidgets();
        });
    }

    /** Everything saved so far; there is no limit. */
    private static List<String> saved() {
        List<String> list = new ArrayList<>();
        int count = Integer.parseInt(Config.get("playlist_count", "6"));
        for (int i = 0; i < count; i++) {
            String entry = Config.get("playlist" + i, "");
            if (!entry.isEmpty()) list.add(entry);
        }
        return list;
    }

    private static void store(List<String> list) {
        int old = Integer.parseInt(Config.get("playlist_count", "6"));
        for (int i = 0; i < Math.max(old, list.size()); i++) {
            Config.set("playlist" + i, i < list.size() ? list.get(i) : "");
        }
        Config.set("playlist_count", String.valueOf(list.size()));
        Config.save();
    }

    private void add(String uri, String name) {
        List<String> list = saved();
        if (list.stream().anyMatch(entry -> entry.startsWith(uri + "|"))) {
            message = "Already saved";
            return;
        }
        list.add(uri + "|" + name);
        store(list);
        savedScroll = list.size();  // jump to the new one
        message = "Saved";
        if (minecraft.screen == this) rebuildWidgets();
    }

    private void addFromClipboard() {
        Matcher link = LINK.matcher(minecraft.keyboardHandler.getClipboard());
        if (!link.find()) {
            message = "Copy a link first";
            return;
        }
        String kind = link.group(1);
        String uri = "spotify:" + kind + ":" + link.group(2);
        String address = "https://open.spotify.com/" + kind + "/" + link.group(2);
        message = "Adding...";
        SpotifyWeb.name(address, name -> add(uri, name == null ? "My " + kind : name));
    }

    private void remove(int index) {
        List<String> list = saved();
        if (index < list.size()) list.remove(index);
        store(list);
        message = "Removed";
        rebuildWidgets();
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int step = (int) -Math.signum(scrollY);
        if (mouseX < left() + 114) savedScroll += step;
        else if (results != null) resultScroll += step;
        else return false;
        rebuildWidgets();
        return true;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        if (minecraft.level == null) Sky.draw(g, width, height);
        int x = left();
        int y = top();
        g.fill(x, y, x + 320, y + 232, 0xFF000000);
        g.fill(x + 4, y + 26, x + 112, y + 202, 0xFF121212);
        g.fill(x + 116, y + 26, x + 316, y + 202, 0xFF181818);

        String track = Spotify.track();
        boolean playing = !track.equals("Spotify not playing");
        if (playing) lastTrack = track;

        if (results != null) return;

        int coverX = x + 170;
        int coverY = y + 32;
        Identifier cover = lastTrack.isEmpty() ? null : SpotifyWeb.cover(lastTrack);
        if (cover != null) {
            g.blit(RenderPipelines.GUI_TEXTURED, cover, coverX, coverY, 0, 0, 92, 92, 92, 92);
        } else {
            g.fillGradient(coverX, coverY, coverX + 92, coverY + 92, 0xFF1ED760, 0xFF0B4D25);
            g.pose().pushMatrix();
            g.pose().translate(coverX + 46, coverY + 30);
            g.pose().scale(4.0F, 4.0F);
            g.drawCenteredString(font, "\u266B", 0, 0, 0xFFFFFFFF);
            g.pose().popMatrix();
        }

        // moving bars while a song is playing
        long time = System.currentTimeMillis();
        for (int i = 0; i < 14; i++) {
            int h = playing ? 3 + (int) (Math.abs(Math.sin(time / 220.0 + i * 1.7)) * 13) : 2;
            int bar = x + 162 + i * 8;
            g.fill(bar, y + 174 - h, bar + 5, y + 174, 0xFF1ED760);
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        int x = left();
        int y = top();
        g.drawString(font, "\u00A7lSpotify", x + 8, y + 10, 0xFF1ED760);
        g.drawString(font, "Saved (" + saved().size() + ")", x + 8, y + 30, 0xFFB3B3B3);
        g.drawString(font, message, x + 8, y + 186, 0xFF1ED760);

        if (results != null) return;

        // "Artist - Song" goes on two lines
        boolean playing = !Spotify.track().equals("Spotify not playing");
        String[] parts = lastTrack.split(" - ", 2);
        String song = parts.length == 2 ? parts[1] : lastTrack;
        String artist = parts.length == 2 ? parts[0] : "";
        if (lastTrack.isEmpty()) {
            song = "Nothing playing";
            artist = "Press play in Spotify";
        } else if (!playing) {
            artist = "Paused - " + artist;
        }
        g.drawCenteredString(font, font.plainSubstrByWidth(song, 190), x + 216, y + 130, 0xFFFFFFFF);
        g.drawCenteredString(font, font.plainSubstrByWidth(artist, 190), x + 216, y + 143, 0xFFB3B3B3);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (search.isFocused()) {
            // Enter searches; Right Shift must not close the screen while typing
            if (event.key() == 257 || event.key() == 335) {
                search();
                return true;
            }
        } else if (FalakClient.menuKey.matches(event)) {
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
