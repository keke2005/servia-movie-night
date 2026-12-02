package com.example.movienight;

import javafx.animation.ScaleTransition;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.util.Duration;

public class MovieCard extends VBox {
    private final ImageView poster;
    private final Label movieTitle;
    public void setCardWidth(double width) {
        setPrefWidth(width);
        setMinWidth(width);
        setMaxWidth(width);
        poster.setFitWidth(width - 12);
        poster.setFitHeight((width - 12) * 9.0 / 16.0);
        movieTitle.setMaxWidth(width - 12);
    }
    public MovieCard(Movie movie, Runnable onClick, Runnable onDetails) {
        setPrefWidth(157);
        setMinWidth(157);
        setMaxWidth(157);
        setSpacing(5);
        getStyleClass().add("moviecard-control");
        ImageView imageView = new ImageView();
        imageView.setFitWidth(145);
        imageView.setFitHeight(82);
        imageView.setPreserveRatio(true);
        try {
            imageView.setImage(new Image(movie.getThumbnailUrl(), true));
        }
        catch (IllegalArgumentException ignored) {
            /* Keep the title card usable. */ }

        Label overlay = new Label("▶  WATCH TRAILER");
        overlay.getStyleClass().add("moviecard-overlay");
        overlay.setVisible(false);
        overlay.setMouseTransparent(true);
        imageView.setMouseTransparent(true);
        StackPane imageBox = new StackPane(imageView, overlay);
        imageBox.setAlignment(Pos.CENTER);
        imageBox.setPickOnBounds(true);

        poster = imageView;
        Label title = new Label(movie.getTitle());
        movieTitle = title;
        title.setWrapText(false);
        title.setTextOverrun(javafx.scene.control.OverrunStyle.ELLIPSIS);
        title.setMaxWidth(149);
        title.getStyleClass().add("moviecard-title");
        Label details = new Label("♡  Details");
        details.getStyleClass().add("details-link");
        details.setOnMouseClicked(event -> {
            event.consume();
            onDetails.run();
        });
        getChildren().addAll(imageBox, title, details);

        ScaleTransition grow = new ScaleTransition(Duration.millis(180), this);
        grow.setToX(1.06);
        grow.setToY(1.06);
        setOnMouseEntered(event -> {
            overlay.setVisible(true);
            setEffect(new DropShadow(18, Color.web("#f4c95a")));
            grow.playFromStart();
            SoundUtil.hover();
        });
        setOnMouseExited(event -> {
            overlay.setVisible(false); setEffect(null);
            grow.stop();
            setScaleX(1.0); setScaleY(1.0);
        });
        setOnMouseClicked(event -> {
            onClick.run(); SoundUtil.click(); });
        imageBox.setOnMouseClicked(event -> {
            event.consume(); onClick.run(); SoundUtil.click(); });
        title.setOnMouseClicked(event -> {
            event.consume(); onClick.run(); SoundUtil.click(); });
        setCursor(javafx.scene.Cursor.HAND);
    }
}
