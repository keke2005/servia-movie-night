
package com.example.movienight;
import javafx.animation.*;
import javafx.application.Application;
import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.image.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.Duration;
import java.util.*;
public class Main extends Application {
    private final BorderPane root = new BorderPane();
    private final GuestStore accounts = new GuestStore();
    private Stage primaryStage;
    private String currentPage = "Home";
    private final List<Movie> featured = new ArrayList<>();
    private int featuredIndex = 0;
    private Timeline bannerTimer;
    private PlayerView currentPlayer;

    private void stopCurrentPlayer() {
        if (currentPlayer != null) {
            currentPlayer.stop();
            currentPlayer = null;
        }
    }
    private String filter = "All";
    private String search = "";
    private VBox content;
    private ScrollPane pageScroll;
    private VBox sidebarView;
    private HBox topHeader;
    private Label profileLabel;
    private VBox mainShell;
    private Scene appScene;
    private final String bg = "#101b20", panel = "#18262c", muted = "#9daeb4";
    @Override

    public void start(Stage stage) {
        primaryStage = stage;
        SoundUtil.setMuted(!accounts.sound());
        for (String genre : MovieData.CATEGORIES) featured.addAll(MovieData.getMovies(genre).subList(0, 3));
        root.getStyleClass().add("main-root");
        root.setLeft(sidebar());
        root.setCenter(mainArea());
        Scene scene = new Scene(root, 1260, 800);
        appScene = scene;
        scene.getStylesheets().add(getClass().getResource("/servia.css").toExternalForm());
        scene.widthProperty().addListener((obs, oldValue, newValue) -> updateResponsiveLayout());
        scene.heightProperty().addListener((obs, oldValue, newValue) -> updateResponsiveLayout());
        stage.setTitle("Servia • Movie Night");
        stage.setMinWidth(480);
        stage.setMinHeight(420);
        stage.setScene(scene);
        stage.show();
        updateResponsiveLayout();
        showSection("Home");
        stage.setOnCloseRequest(e -> {
            stopCurrentPlayer();
            if (bannerTimer != null) bannerTimer.stop();
            PlayerView.shutdownServer();
        });
    }

    private Node sidebar() {
        VBox side = new VBox(12);
        sidebarView = side;
        side.setPrefWidth(195);
        side.setPadding(new Insets(28, 15, 20, 20));
        side.getStyleClass().add("main-side");
        Label logo = new Label("▣  servia");
        logo.getStyleClass().add("main-logo");
        side.getChildren().addAll(logo, spacer(15));
        side.getChildren().addAll(nav("⌂  Home", () -> showSection("Home")), nav("♡  Favourites", () -> showSection("Favourites")), nav("◷  Recently watched", () -> showSection("Recently watched")), nav("▣  Coming soon", () -> showSection("Coming soon")), nav("◈  Trending", () -> showSection("Trending")), spacer(25), nav("⚙  Settings", () -> showSection("Settings")), nav("◉  My library", () -> showSection("My library")), nav("ⓘ  Support", () -> showSection("Support")));
        Region grow = new Region();
        VBox.setVgrow(grow, Priority.ALWAYS);
        side.getChildren().add(grow);
        Label bottom = new Label("MOVIE NIGHT\nDiscover your next favourite");
        bottom.setWrapText(true);
        bottom.getStyleClass().add("main-bottom");
        side.getChildren().add(bottom);
        return side;
    }

    private Node nav(String name, Runnable action) {
        Label item = new Label(name);
        item.setMaxWidth(Double.MAX_VALUE);
        item.setPadding(new Insets(12));
        item.getStyleClass().add("main-item");
        item.setOnMouseClicked(e -> action.run());
        return item;
    }

    private Region spacer(double height) {
        Region r = new Region();
        r.setMinHeight(height);
        return r;
    }

    private Node mainArea() {
        VBox shell = new VBox(14);
        mainShell = shell;
        shell.setPadding(new Insets(20, 25, 20, 25));
        shell.getStyleClass().add("main-shell");
        HBox header = new HBox(14);
        topHeader = header;
        header.setAlignment(Pos.CENTER_LEFT);
        Label selector = new Label("Movies  ⌄");
        selector.setPadding(new Insets(11, 19, 11, 19));
        selector.getStyleClass().add("main-selector");
        TextField query = new TextField();
        query.setPromptText("⌕  Movies, series, shows...");
        query.getStyleClass().add("main-query");
        HBox.setHgrow(query, Priority.ALWAYS);
        query.textProperty().addListener((obs, old, value) -> {
            search = value.trim().toLowerCase();
            filter = "All";
            if(!currentPage.equals("Home")) currentPage = "Home";
            rebuild();
        });
        Label profile = new Label("●  My library  ⌄");
        profileLabel = profile;
        profile.setCursor(javafx.scene.Cursor.HAND);
        profile.setOnMouseClicked(e -> showSection("My library"));
        profile.getStyleClass().add("main-profile");
        Label menu = new Label("☰");
        menu.setPadding(new Insets(10));
        menu.getStyleClass().add("main-menu");
        menu.setOnMouseClicked(e -> {
            ContextMenu navigation = new ContextMenu();
            for (String page : List.of("Home", "Favourites", "Recently watched", "Trending", "Coming soon", "Settings", "My library", "Support")) {
                MenuItem item = new MenuItem(page);
                item.setOnAction(a -> showSection(page));
                navigation.getItems().add(item);
            }
            navigation.show(menu, javafx.geometry.Side.BOTTOM, 0, 0);
        });
        menu.visibleProperty().bind(root.widthProperty().lessThan(690));
        menu.managedProperty().bind(menu.visibleProperty());
        header.getChildren().addAll(menu, selector, query, profile);
        selector.setCursor(javafx.scene.Cursor.HAND);
        selector.setOnMouseClicked(e -> showSection("Home"));
        content = new VBox(24);
        content.setPadding(new Insets(0, 3, 20, 3));
        pageScroll = new ScrollPane(content);
        pageScroll.setFitToWidth(true);
        pageScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        pageScroll.getStyleClass().add("main-pagescroll");
        VBox.setVgrow(pageScroll, Priority.ALWAYS);
        shell.getChildren().addAll(header, pageScroll);
        rebuild();
        if (appScene != null) updateResponsiveLayout();
        return shell;
    }

    private void rebuild() {
        if (content == null) return;
        if (bannerTimer != null) bannerTimer.stop();
        if (!currentPage.equals("Home")) {
            if(bannerTimer != null) bannerTimer.stop();
            buildSection();
            return;
        }
        content.getChildren().clear();
        if (search.isEmpty()) {
            content.getChildren().add(banner());
            content.getChildren().add(tabs());
        } else {
            Label results = title("Search results for “" + search + "”");
            content.getChildren().add(results);
        }
        int count = 0;
        for (String genre : MovieData.CATEGORIES) {
            if (!filter.equals("All") && !filter.equals(genre)) continue;
            List<Movie> movies = MovieData.getMovies(genre).stream().filter(m -> m.getTitle().toLowerCase().contains(search)).toList();
            if (!movies.isEmpty()) {
                content.getChildren().add(movieRow(genre, movies));
                count += movies.size();
            }
        }
        if (count == 0) content.getChildren().add(title("No movies found. Try another search."));
    }

    private Node banner() {
        Movie movie = featured.get(featuredIndex % featured.size());
        StackPane hero = new StackPane();
        hero.setMinHeight(220);
        hero.setPrefHeight(265);
        hero.setMaxHeight(300);
        hero.prefHeightProperty().bind(root.widthProperty().multiply(0.18).add(25));
        hero.getStyleClass().add("main-hero");
        ImageView image = new ImageView(new Image(movie.getThumbnailUrl(), true));
        image.setPreserveRatio(false);
        image.fitWidthProperty().bind(hero.widthProperty());
        image.fitHeightProperty().bind(hero.heightProperty());

        Runnable cropHero = () -> {
            Image source = image.getImage();
            double iw = source == null ? 0 : source.getWidth();
            double ih = source == null ? 0 : source.getHeight();
            double w = hero.getWidth(), h = hero.getHeight();
            if (iw <= 0 || ih <= 0 || w <= 0 || h <= 0) return;
            double targetRatio = w / h, imageRatio = iw / ih;
            if (imageRatio > targetRatio) {
                double cropW = ih * targetRatio;
                image.setViewport(new javafx.geometry.Rectangle2D((iw - cropW) / 2, 0, cropW, ih));
            } else {
                double cropH = iw / targetRatio;
                image.setViewport(new javafx.geometry.Rectangle2D(0, (ih - cropH) / 2, iw, cropH));
            }
        };
        hero.widthProperty().addListener((o, a, b) -> cropHero.run());
        hero.heightProperty().addListener((o, a, b) -> cropHero.run());
        image.imageProperty().addListener((o, a, b) -> cropHero.run());
        image.getImage().progressProperty().addListener((o, a, b) -> cropHero.run());
        Rectangle clip = new Rectangle();
        clip.setArcWidth(28);
        clip.setArcHeight(28);
        clip.widthProperty().bind(hero.widthProperty());
        clip.heightProperty().bind(hero.heightProperty());
        hero.setClip(clip);
        Rectangle shade = new Rectangle();
        shade.widthProperty().bind(hero.widthProperty());
        shade.heightProperty().bind(hero.heightProperty());
        shade.setFill(new javafx.scene.paint.LinearGradient(0, 0, 1, 0, true, javafx.scene.paint.CycleMethod.NO_CYCLE,
                new javafx.scene.paint.Stop(0, Color.rgb(10, 19, 24, .93)), new javafx.scene.paint.Stop(.65, Color.rgb(10, 19, 24, .25)), new javafx.scene.paint.Stop(1, Color.rgb(10, 19, 24, .08))));
        VBox info = new VBox(13);
        info.setMaxWidth(440);
        info.prefWidthProperty().bind(hero.widthProperty().multiply(0.65));
        info.setPadding(new Insets(18));
        info.setAlignment(Pos.CENTER_LEFT);
        Label chips = new Label("TRENDING     •     " + movie.getCategory().toUpperCase() + "     •     HD");
        chips.getStyleClass().add("main-chips");
        Label name = new Label(movie.getTitle());
        name.setWrapText(true);
        name.getStyleClass().add("main-name");
        Label desc = new Label("Explore the latest trailers. Pick a movie and enjoy the preview directly from YouTube.");
        desc.setWrapText(true);
        desc.getStyleClass().add("main-desc");
        CustomButton watch = new CustomButton("▶  PLAY TRAILER");
        watch.setMaxWidth(175);
        watch.setPrefWidth(175);
        watch.setAction(() -> showPlayer(movie));
        info.getChildren().addAll(chips, name, desc, watch);
        StackPane.setAlignment(info, Pos.CENTER_LEFT);
        HBox arrows = new HBox(10);
        arrows.setPadding(new Insets(15));
        arrows.setAlignment(Pos.BOTTOM_RIGHT);
        arrows.getChildren().addAll(arrow("❮", () -> changeFeature(-1)), arrow("❯", () -> changeFeature(1)));
        StackPane.setAlignment(arrows, Pos.BOTTOM_RIGHT);
        image.setMouseTransparent(true);
        shade.setMouseTransparent(true);
        arrows.setPickOnBounds(false);
        info.setPickOnBounds(false);
        hero.getChildren().addAll(image, shade, info, arrows);
        if (bannerTimer != null) bannerTimer.stop();
        bannerTimer = new Timeline(new KeyFrame(Duration.seconds(7), e -> changeFeature(1)));
        bannerTimer.setCycleCount(Animation.INDEFINITE);
        bannerTimer.play();
        return hero;
    }

    private void changeFeature(int direction) {
        featuredIndex = Math.floorMod(featuredIndex + direction, featured.size());
        if (search.isEmpty() && !content.getChildren().isEmpty()) {
            content.getChildren().set(0, banner());
        }
    }

    private Node tabs() {
        FlowPane row = new FlowPane(9, 9);
        row.setAlignment(Pos.CENTER_LEFT);
        for (String genre : List.of("All", "Action", "Comedy", "Drama")) {
            Label tab = new Label(genre.equals("All") ? "Trending" : genre);
            boolean active = filter.equals(genre);
            tab.setPadding(new Insets(9, 18, 9, 18));
            tab.getStyleClass().add(active ? "genre-active" : "genre-tab");
            tab.setOnMouseClicked(e -> setFilter(genre));
            row.getChildren().add(tab);
        }
        return row;
    }

    private void setFilter(String genre) {
        currentPage = "Home";
        filter = genre;
        search = "";
        rebuild();
        if (pageScroll != null) pageScroll.setVvalue(0);
    }

    private Node movieRow(String genre, List<Movie> movies) {
        VBox section = new VBox(12);
        HBox heading = new HBox();
        heading.setAlignment(Pos.CENTER_LEFT);
        Label label = title(genre + " Movies");
        Region grow = new Region();
        HBox.setHgrow(grow, Priority.ALWAYS);
        heading.getChildren().addAll(label, grow);
        HBox cards = new HBox(14);
        cards.setPadding(new Insets(12, 5, 16, 5));
        for (Movie movie : movies) cards.getChildren().add(new MovieCard(movie, () -> showPlayer(movie), () -> showDetails(movie)));
        ScrollPane scroll = new ScrollPane(cards);
        scroll.setFitToHeight(true);
        scroll.setPannable(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setPrefHeight(195);
        scroll.setMinHeight(195);
        // Fit exactly five cards into the available viewport
        scroll.viewportBoundsProperty().addListener((obs, oldBounds, bounds) -> {
            int visibleCards = bounds.getWidth() >= 920 ? 5 : bounds.getWidth() >= 690 ? 4 : bounds.getWidth() >= 480 ? 3 : 2;
            double cardWidth = Math.max(105, (bounds.getWidth() - 10 - (visibleCards - 1) * 14) / visibleCards);
            for (Node card : cards.getChildren()) {
                if (card instanceof MovieCard movieCard) movieCard.setCardWidth(cardWidth);
            }
            double rowHeight = (cardWidth - 12) * 9.0 / 16.0 + 90;
            scroll.setPrefHeight(rowHeight);
            scroll.setMinHeight(rowHeight);
        });
        scroll.getStyleClass().add("main-scroll");
        scroll.addEventFilter(javafx.scene.input.ScrollEvent.SCROLL, e -> {
            if (e.getDeltaY() != 0 && e.isShiftDown()) {
                double range = cards.getWidth() - scroll.getViewportBounds().getWidth();
                if (range > 0) scroll.setHvalue(Math.max(0, Math.min(1, scroll.getHvalue()-e.getDeltaY()/range)));
                e.consume();
            }
        });
        HBox controls = new HBox(8);
        controls.setAlignment(Pos.CENTER_RIGHT);
        controls.getChildren().addAll(arrow("❮", () -> slideRow(scroll, -1)), arrow("❯", () -> slideRow(scroll, 1)));
        heading.getChildren().add(controls);
        section.getChildren().addAll(heading, scroll);
        return section;
    }

    private void slideRow(ScrollPane scroll, int direction) {
        Node child = scroll.getContent();
        double overflow = child.getBoundsInLocal().getWidth() - scroll.getViewportBounds().getWidth();
        if (overflow <= 0) return;
        double start = scroll.getHvalue();
        double end = Math.max(0, Math.min(1, start + direction * scroll.getViewportBounds().getWidth() * 0.7 / overflow));
        Timeline movement = new Timeline(new KeyFrame(Duration.millis(330),
                new KeyValue(scroll.hvalueProperty(), end, Interpolator.EASE_BOTH)));
        movement.play();
    }

    private Label title(String text) {
        Label l = new Label(text);
        l.getStyleClass().add("main-l");
        return l;
    }

    private Node arrow(String symbol, Runnable action) {
        Label l = new Label(symbol);
        l.setPadding(new Insets(10, 14, 10, 14));
        l.getStyleClass().add("main-l-2");
        l.setOnMouseClicked(e -> action.run());
        return l;
    }

    private void showMessage(String heading, String message) {
        stopCurrentPlayer();
        if (bannerTimer != null) bannerTimer.stop();
        VBox box = new VBox(22, title(heading), new Label(message));
        box.setPadding(new Insets(45));
        box.getStyleClass().add("main-box");
        CustomButton back = new CustomButton("←  BACK HOME");
        back.setAction(() -> {
            showSection("Home");
            updateResponsiveLayout();
        });
        box.getChildren().add(back);
        root.setCenter(box);
    }

    private void showPlayer(Movie movie) {
        accounts.watched(movie);
        if (bannerTimer != null) bannerTimer.stop();
        stopCurrentPlayer();
        currentPlayer = new PlayerView(movie, () -> {
            stopCurrentPlayer();
            showSection("Home");
            updateResponsiveLayout();
        });
        try {
            root.setCenter(currentPlayer.createView());
            System.out.println("Opening trailer: " + movie.getTitle());
        } catch (RuntimeException | LinkageError error) {
            error.printStackTrace();
            showMessage("Trailer could not open", error.toString());
        }
    }

    private List<Movie> allMovies() {
        List<Movie> movies = new ArrayList<>();
        for (String genre : MovieData.CATEGORIES) movies.addAll(MovieData.getMovies(genre));
        return movies;
    }

    private void showSection(String page) {
        stopCurrentPlayer();
        if(bannerTimer != null)bannerTimer.stop();
        currentPage = page;
        root.setCenter(mainShell);
        rebuild();
        pageScroll.setVvalue(0);
        updateResponsiveLayout();
    }

    private void buildSection() {
        content.getChildren().clear();
        content.getChildren().add(title(currentPage));
        switch(currentPage) {
            case "Favourites", "Recently watched" -> {
                Set<String> ids = accounts.items(currentPage.equals("Favourites")?"favorites":"history");
                List<Movie> movies = allMovies().stream().filter(m -> ids.contains(m.getYoutubeId())).toList();
                if(movies.isEmpty())content.getChildren().add(note("No movies here yet. Open a movie to add it to your favourites or watch history."));
                else content.getChildren().add(movieRow(currentPage, movies));
            }
            case "Trending" -> {
                for(String genre:MovieData.CATEGORIES) content.getChildren().add(movieRow(genre, MovieData.getMovies(genre).subList(0, Math.min(8, MovieData.getMovies(genre).size()))));
            }
            case "Coming soon" -> content.getChildren().add(note("Coming Soon is a demo section. Release dates are not available in the bundled movie catalogue."));
            case "Settings" -> {
                CheckBox sound = new CheckBox("Enable interface sound effects");
                sound.setSelected(accounts.sound());
                sound.getStyleClass().add("main-sound");
                sound.selectedProperty().addListener((o, a, b) -> {
                    accounts.sound(b);
                    SoundUtil.setMuted(!b);
                });
                content.getChildren().addAll(note("Your settings are saved locally on this computer."), sound);
            }
            case "My library" -> content.getChildren().add(note("Your favourites, trailer history and settings are saved on this computer. No account is required."));
            case "Support" -> content.getChildren().add(note("Click any movie poster to stream its YouTube preview. Select Details to save a favourite. Use the arrows to browse more titles. Favourites and history are saved on this computer."));
            default -> {
            }
        }
    }

    private Label note(String message) {
        Label l = new Label(message);
        l.setWrapText(true);
        l.getStyleClass().add("main-l-3");
        return l;
    }

    private void showDetails(Movie movie) {
        if(bannerTimer != null)bannerTimer.stop();
        stopCurrentPlayer();
        VBox details = new VBox(17);
        details.setPadding(new Insets(26));
        details.getStyleClass().add("main-details");
        ImageView poster = new ImageView(new Image(movie.getThumbnailUrl(), true));
        poster.fitWidthProperty().bind(root.widthProperty().multiply(0.65));
        poster.setFitHeight(236);
        poster.setPreserveRatio(true);
        Label heading = title(movie.getTitle());
        Label genre = note("Genre: "+movie.getCategory()+"   •   YouTube trailer preview");
        Label message = note("Select Play Trailer to watch the official preview inside Servia. Availability depends on YouTube embedding permissions.");
        CustomButton play = new CustomButton("▶  PLAY TRAILER");
        play.setAction(() -> showPlayer(movie));
        CustomButton fav = new CustomButton(accounts.isFavorite(movie)?"♥  REMOVE FAVOURITE":"♡  ADD TO FAVOURITES");
        fav.setAction(() -> {
            accounts.toggleFavorite(movie);
            showDetails(movie);
        });
        CustomButton back = new CustomButton("←  BACK TO MOVIES");
        back.setAction(() -> showSection("Home"));
        FlowPane actions = new FlowPane(12, 12);
        actions.getChildren().addAll(play, fav, back);
        actions.setAlignment(Pos.CENTER_LEFT);
        details.getChildren().addAll(heading, poster, genre, message, actions);
        ScrollPane scroll = new ScrollPane(details);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("main-scroll-2");
        root.setCenter(scroll);
    }

    private void updateResponsiveLayout() {
        if (appScene == null || sidebarView == null || mainShell == null) return;
        double width = appScene.getWidth();
        boolean compact = width < 1000;
        boolean narrow = width < 690;

        if (root.getCenter() == mainShell && root.getLeft() != sidebarView && !narrow) root.setLeft(sidebarView);
        if (narrow && root.getLeft() == sidebarView) root.setLeft(null);
        sidebarView.setPrefWidth(compact ? 145 : 195);
        sidebarView.setPadding(new Insets(20, compact ? 8 : 15, 15, compact ? 8 : 20));
        mainShell.setPadding(new Insets(narrow ? 10 : 20, narrow ? 10 : 25, 12, narrow ? 10 : 25));
        if (profileLabel != null) {
            profileLabel.setVisible(!compact);
            profileLabel.setManaged(!compact);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}

