package dev.falak.client;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/** Talks to the Spotify desktop app on this computer. No login or password needed. */
public final class Spotify {
    public enum Action { PLAY_PAUSE, NEXT, PREVIOUS }

    private static final String OS = System.getProperty("os.name").toLowerCase(Locale.ROOT);
    private static final ScheduledExecutorService WORKER = Executors.newSingleThreadScheduledExecutor(task -> {
        Thread thread = new Thread(task, "falak-spotify");
        thread.setDaemon(true);
        return thread;
    });
    private static volatile String track = "Spotify not playing";

    public static String track() {
        return track;
    }

    public static void start() {
        WORKER.scheduleWithFixedDelay(() -> {
            if (Config.on("spotify_hud")) refresh();
        }, 1, 5, TimeUnit.SECONDS);
    }

    public static void send(Action action) {
        WORKER.execute(() -> {
            if (OS.contains("win")) {
                int key = switch (action) {
                    case PLAY_PAUSE -> 179;
                    case NEXT -> 176;
                    case PREVIOUS -> 177;
                };
                run("powershell", "-NoProfile", "-Command",
                        "(New-Object -ComObject WScript.Shell).SendKeys([char]" + key + ")");
            } else {
                String mac = switch (action) {
                    case PLAY_PAUSE -> "playpause";
                    case NEXT -> "next track";
                    case PREVIOUS -> "previous track";
                };
                String linux = switch (action) {
                    case PLAY_PAUSE -> "play-pause";
                    case NEXT -> "next";
                    case PREVIOUS -> "previous";
                };
                if (OS.contains("mac")) run("osascript", "-e", "tell application \"Spotify\" to " + mac);
                else run("playerctl", "-p", "spotify", linux);
            }
            WORKER.schedule(Spotify::refresh, 800, TimeUnit.MILLISECONDS);
        });
    }

    public static void open() {
        WORKER.execute(() -> {
            if (OS.contains("win")) run("rundll32", "url.dll,FileProtocolHandler", "spotify:");
            else if (OS.contains("mac")) run("open", "spotify:");
            else run("xdg-open", "spotify:");
        });
    }

    /** Opens the Spotify website in a small browser window with no tabs or address bar. */
    public static void openMini() {
        WORKER.execute(() -> {
            String app = "--app=https://open.spotify.com";
            String size = "--window-size=420,700";
            if (OS.contains("win")) run("cmd", "/c", "start", "", "msedge", app, size);
            else if (OS.contains("mac")) run("open", "-na", "Google Chrome", "--args", app, size);
            else run("sh", "-c", "google-chrome " + app + " " + size + " >/dev/null 2>&1 &");
        });
    }

    private static void refresh() {
        String result;
        if (OS.contains("win")) {
            result = run("powershell", "-NoProfile", "-Command",
                    "[Console]::OutputEncoding=[Text.Encoding]::UTF8; "
                    + "Get-Process Spotify -ErrorAction SilentlyContinue | "
                    + "Where-Object { $_.MainWindowTitle } | "
                    + "Select-Object -First 1 -ExpandProperty MainWindowTitle");
            // While paused the window is just called "Spotify", "Spotify Free" and so on.
            if (result.startsWith("Spotify")) result = "";
        } else if (OS.contains("mac")) {
            result = run("osascript", "-e",
                    "if application \"Spotify\" is running then tell application \"Spotify\" to "
                    + "return artist of current track & \" - \" & name of current track");
        } else {
            result = run("playerctl", "-p", "spotify", "metadata", "--format", "{{artist}} - {{title}}");
        }
        track = result.isEmpty() ? "Spotify not playing" : result;
    }

    private static String run(String... command) {
        try {
            Process process = new ProcessBuilder(command)
                    .redirectError(ProcessBuilder.Redirect.DISCARD)
                    .start();
            if (!process.waitFor(4, TimeUnit.SECONDS)) {
                process.destroyForcibly();
                return "";
            }
            return new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8).trim();
        } catch (IOException e) {
            return "";
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "";
        }
    }
}
