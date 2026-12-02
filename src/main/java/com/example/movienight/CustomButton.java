package com.example.movienight;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

public class CustomButton extends StackPane {
    private final Label label;
    private Runnable action = () -> {};

    public CustomButton(String text) {
        label = new Label(text);
        label.getStyleClass().add("custombutton-label");
        setAlignment(Pos.CENTER);
        setPadding(new Insets(10, 16, 10, 16));
        getStyleClass().add("custombutton-control");
        label.setMouseTransparent(true);
        setPickOnBounds(true);
        setCursor(javafx.scene.Cursor.HAND);
        getChildren().add(label);
        setOnMouseEntered(event -> {
            
            SoundUtil.hover();
        });
        setOnMouseClicked(event -> {
            action.run();
            SoundUtil.click();
            event.consume();
        });
    }
    public void setText(String text) {
        label.setText(text);
    }
    public void setAction(Runnable action) {
        this.action = action;
    }
}
