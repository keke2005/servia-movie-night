package com.example.movienight;

import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.util.Duration;

public class LoadingAnimation extends StackPane {
    public LoadingAnimation() {
        getStyleClass().add("loadinganimation-control");
        HBox dots = new HBox(12);
        dots.setAlignment(Pos.CENTER);
        for (int i = 0; i < 3; i++) {
            Circle dot = new Circle(8, Color.web("#f4c95a"));
            ScaleTransition scale = new ScaleTransition(Duration.millis(350), dot);
            scale.setFromX(0.65);
            scale.setFromY(0.65);
            scale.setToX(1.25);
            scale.setToY(1.25);
            scale.setAutoReverse(true);
            scale.setCycleCount(Animation.INDEFINITE);
            scale.setDelay(Duration.millis(i * 140));
            scale.play();
            FadeTransition fade = new FadeTransition(Duration.millis(350), dot);
            fade.setFromValue(0.45);
            fade.setToValue(1.0);
            fade.setAutoReverse(true);
            fade.setCycleCount(Animation.INDEFINITE);
            fade.setDelay(Duration.millis(i * 140));
            fade.play();
            dots.getChildren().add(dot);
        }
        Label text = new Label("LOADING TRAILER...");
        text.getStyleClass().add("loadinganimation-text");
        VBox content = new VBox(18, dots, text);
        content.setAlignment(Pos.CENTER);
        getChildren().add(content);
        setMouseTransparent(true);
    }

    public void hide() {
        setVisible(false);
        setManaged(false);
    }
}
