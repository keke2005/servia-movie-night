package com.example.movienight;

import com.sun.net.httpserver.HttpServer;
import javafx.concurrent.Worker;
import javafx.beans.value.ChangeListener;
import javafx.stage.Stage;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executors;

public class PlayerView {
    private static HttpServer playerServer;

    private final Movie movie;
    private final Runnable onBack;
    private boolean playing = true;
    private boolean muted;
    private WebEngine activeEngine;
    private Runnable exitFullscreen = () -> {};

    public PlayerView(Movie movie, Runnable onBack) {
        this.movie = movie;
        this.onBack = onBack;
    }

    private static synchronized int startPlayerServer() throws IOException {
        if (playerServer != null) {
            return playerServer.getAddress().getPort();
        }

        HttpServer server =
                HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        int port = server.getAddress().getPort();

        server.createContext("/player/", exchange -> {
            String path = exchange.getRequestURI().getPath();
            String videoId = path.substring("/player/".length());

            if (!videoId.matches("[A-Za-z0-9_-]{11}")) {
                exchange.sendResponseHeaders(400, -1);
                exchange.close();
                return;
            }

            String origin = "http://127.0.0.1:" + port;
            String html = """
                <!doctype html>
                <html>
                <head>
                  <meta name="referrer" content="strict-origin-when-cross-origin">
                  <style>
                    html, body, iframe {
                      display: block;
                      overflow: hidden;
                      width: 100%%;
                      height: 100%%;
                      margin: 0;
                      border: 0;
                      background: #000;
                    }
                  </style>
                </head>
                <body>
                  <iframe
                    src="https://www.youtube.com/embed/%s?autoplay=1&rel=0&enablejsapi=1&origin=%s"
                    referrerpolicy="strict-origin-when-cross-origin"
                    allow="autoplay; encrypted-media; picture-in-picture"
                    allowfullscreen>
                  </iframe>
                </body>
                </html>
                """.formatted(videoId, origin);

            byte[] body = html.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set(
                    "Content-Type", "text/html; charset=UTF-8");
            exchange.sendResponseHeaders(200, body.length);

            try (var output = exchange.getResponseBody()) {
                output.write(body);
            }
        });

        server.setExecutor(Executors.newCachedThreadPool(task -> {
            Thread thread = new Thread(task, "youtube-player-page");
            thread.setDaemon(true);
            return thread;
        }));

        server.start();
        playerServer = server;
        return port;
    }

    public static void shutdownServer() {
        if (playerServer != null) {
            playerServer.stop(0);
            playerServer = null;
        }
    }

    public Node createView() {
        BorderPane page = new BorderPane();
        page.setPadding(new Insets(18));
        page.getStyleClass().add("playerview-page");

        CustomButton back = new CustomButton("‹  BACK TO MOVIES");
        back.setAction(() -> {
            stop(); onBack.run(); });

        Label title = new Label(movie.getTitle());
        title.getStyleClass().add("playerview-title");

        VBox top = new VBox(14, back, title);
        top.setPadding(new Insets(0, 0, 16, 0));
        page.setTop(top);

        WebView webView = new WebView();
        webView.setPrefSize(1080, 600);
        WebEngine engine = webView.getEngine();
        activeEngine = engine;

        LoadingAnimation loading = new LoadingAnimation();
        StackPane videoArea = new StackPane(webView, loading);
        videoArea.getStyleClass().add("playerview-videoarea");
        page.setCenter(videoArea);

        engine.getLoadWorker().stateProperty().addListener(
                (observable, oldState, newState) -> {
                    if (newState == Worker.State.SUCCEEDED
                            || newState == Worker.State.FAILED
                            || newState == Worker.State.CANCELLED) {
                        loading.hide();
                    }
                }
        );

        try {
            int port = startPlayerServer();
            engine.load("http://127.0.0.1:" + port
                    + "/player/" + movie.getYoutubeId());
        } catch (IOException e) {
            loading.hide();
            Label failure = new Label("Unable to initialize YouTube player: " + e.getMessage());
            failure.setWrapText(true);
            failure.getStyleClass().add("playerview-failure");
            videoArea.getChildren().add(failure);
        }

        CustomButton playPause = new CustomButton("❚❚  PAUSE");
        playPause.setAction(() -> {
            playing = !playing;
            playPause.setText(playing ? "❚❚  PAUSE" : "▶  PLAY");
            sendPlayerCommand(engine, playing ? "playVideo" : "pauseVideo");
        });

        CustomButton muteButton = new CustomButton("MUTE");
        muteButton.setAction(() -> {
            muted = !muted;
            SoundUtil.setMuted(muted);
            muteButton.setText(muted ? "UNMUTE" : "MUTE");
            sendPlayerCommand(engine, muted ? "mute" : "unMute");
        });

        CustomButton fullscreen = new CustomButton("⛶  FULLSCREEN");
        HBox controls = new HBox(12, playPause, muteButton, fullscreen);
        controls.setAlignment(Pos.CENTER);
        controls.setPadding(new Insets(16));
        page.setBottom(controls);

        CustomButton exit = new CustomButton("⛶  EXIT FULLSCREEN");
        exit.setMaxSize(javafx.scene.layout.Region.USE_PREF_SIZE,
                javafx.scene.layout.Region.USE_PREF_SIZE);
        StackPane.setAlignment(exit, Pos.TOP_RIGHT);
        StackPane.setMargin(exit, new Insets(12));
        fullscreen.setAction(() -> {
            if (!(page.getParent() instanceof BorderPane root)
                    || !(page.getScene().getWindow() instanceof Stage stage)) {
                return;
            }
            Node sidebar = root.getLeft();
            root.setLeft(null);
            page.setTop(null);
            page.setBottom(null);
            page.setPadding(Insets.EMPTY);
            videoArea.getChildren().add(exit);

            ChangeListener<Boolean> listener = (observable, oldValue, full) -> {
                if (!full) exitFullscreen.run();
            };
            exitFullscreen = () -> {
                stage.fullScreenProperty().removeListener(listener);
                exitFullscreen = () -> {};
                videoArea.getChildren().remove(exit);
                page.setTop(top);
                page.setBottom(controls);
                page.setPadding(new Insets(18));
                root.setLeft(sidebar);
                if (stage.isFullScreen()) stage.setFullScreen(false);
            };
            exit.setAction(() -> exitFullscreen.run());
            stage.fullScreenProperty().addListener(listener);
            stage.setFullScreen(true);
            if (!stage.isFullScreen()) exitFullscreen.run();
        });

        return page;
    }

    public void stop() {
        exitFullscreen.run();
        if (activeEngine != null) {
            sendPlayerCommand(activeEngine, "stopVideo");
            activeEngine.getLoadWorker().cancel();
            activeEngine.load("about:blank");
            activeEngine = null;
        }
        playing = false;
    }

    private void sendPlayerCommand(WebEngine engine, String command) {
        String script = """
            (function() {
              const frame = document.querySelector('iframe');
              if (frame) {
                frame.contentWindow.postMessage(
                  JSON.stringify({
                    event: 'command',
                    func: '%s',
                    args: []
                  }),
                  '*'
                );
              }
            })();
            """.formatted(command);

        try {
            engine.executeScript(script);
        } catch (RuntimeException ignored) {
        }
    }
}
