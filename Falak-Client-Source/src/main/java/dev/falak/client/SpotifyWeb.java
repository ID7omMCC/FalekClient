package dev.falak.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.NativeImage;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

/** Cover pictures and playlist names from public web pages. No account or key needed. */
final class SpotifyWeb {
    static final int COVER_SIZE = 256;
    private static final Identifier COVER = Identifier.fromNamespaceAndPath("falak", "spotify_cover");
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "falak-cover");
        thread.setDaemon(true);
        return thread;
    });
    private static String wanted = "";
    private static String shown = "";

    /** The cover of this song, or null while there is none. Call from the game thread. */
    static Identifier cover(String track) {
        if (!track.equals(wanted)) {
            wanted = track;
            WORKER.execute(() -> load(track));
        }
        return track.equals(shown) ? COVER : null;
    }

    private static void load(String track) {
        try {
            // extra words like "(feat. ...)" make the search miss
            String term = track.replaceAll("\\(.*?\\)|\\[.*?\\]", "").replace(" - ", " ").trim();
            String json = new String(fetch("https://itunes.apple.com/search?media=music&entity=song&limit=1&term="
                    + encode(term)), StandardCharsets.UTF_8);
            JsonArray results = JsonParser.parseString(json).getAsJsonObject().getAsJsonArray("results");
            if (results.isEmpty()) return;
            String url = results.get(0).getAsJsonObject().get("artworkUrl100").getAsString()
                    .replace("100x100", "300x300");
            BufferedImage source = ImageIO.read(new ByteArrayInputStream(fetch(url)));
            if (source == null) return;

            // the game only reads PNG, so redraw the picture as one
            BufferedImage square = new BufferedImage(COVER_SIZE, COVER_SIZE, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = square.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(source, 0, 0, COVER_SIZE, COVER_SIZE, null);
            g.dispose();
            ByteArrayOutputStream png = new ByteArrayOutputStream();
            ImageIO.write(square, "png", png);
            NativeImage image = NativeImage.read(new ByteArrayInputStream(png.toByteArray()));

            Minecraft mc = Minecraft.getInstance();
            mc.execute(() -> {
                mc.getTextureManager().register(COVER, new DynamicTexture(() -> "falak spotify cover", image));
                shown = track;
            });
        } catch (IOException | RuntimeException ignored) {
            // no cover: the screen shows the music note instead
        }
    }

    record Song(String title, String artist) {
    }

    /** Finds songs for the search bar; gives null if the internet request failed. */
    static void search(String text, Consumer<List<Song>> done) {
        WORKER.execute(() -> {
            List<Song> songs = new ArrayList<>();
            try {
                String json = new String(fetch("https://itunes.apple.com/search?media=music&entity=song&limit=50&term="
                        + encode(text)), StandardCharsets.UTF_8);
                for (JsonElement entry : JsonParser.parseString(json).getAsJsonObject().getAsJsonArray("results")) {
                    JsonObject song = entry.getAsJsonObject();
                    songs.add(new Song(song.get("trackName").getAsString(), song.get("artistName").getAsString()));
                }
            } catch (IOException | RuntimeException e) {
                songs = null;
            }
            List<Song> result = songs;
            Minecraft.getInstance().execute(() -> done.accept(result));
        });
    }

    /** Looks up a playlist's or album's real name, then hands it back on the game thread. */
    static void name(String link, Consumer<String> done) {
        WORKER.execute(() -> {
            String name = null;
            try {
                String json = new String(fetch("https://open.spotify.com/oembed?url=" + encode(link)),
                        StandardCharsets.UTF_8);
                JsonObject object = JsonParser.parseString(json).getAsJsonObject();
                name = object.get("title").getAsString();
            } catch (IOException | RuntimeException ignored) {
            }
            String result = name;
            Minecraft.getInstance().execute(() -> done.accept(result));
        });
    }

    static String encode(String text) {
        return URLEncoder.encode(text, StandardCharsets.UTF_8).replace("+", "%20");
    }

    private static byte[] fetch(String url) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) URI.create(url).toURL().openConnection();
        connection.setConnectTimeout(4000);
        connection.setReadTimeout(4000);
        try (InputStream in = connection.getInputStream()) {
            return in.readAllBytes();
        }
    }
}
