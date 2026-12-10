package io.github.eupedroosouza.musik.ui;

import io.github.eupedroosouza.musik.util.Colors;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.paint.Color;

public class DefaultButton extends Button {

    public DefaultButton() {
        this.configure();
    }

    public DefaultButton(String s) {
        super(s);
        this.configure();
    }

    public DefaultButton(String s, Node node) {
        super(s, node);
        this.configure();
    }

    private void configure() {
        Background defaultBackground = new Background(new BackgroundFill(Color.WHITE, new CornerRadii(8), Insets.EMPTY));
        this.setBackground(defaultBackground);
        this.setAlignment(Pos.CENTER);
        this.setPadding(new Insets(10));
        this.setOnMouseEntered(_ -> this.setBackground(new Background(new BackgroundFill(Color.GHOSTWHITE, new CornerRadii(8), Insets.EMPTY))));
        this.setOnMouseExited(_ -> this.setBackground(defaultBackground));
        this.setCursor(Cursor.HAND);
        this.setTextFill(Colors.DARK_SURFACE);
    }

}
