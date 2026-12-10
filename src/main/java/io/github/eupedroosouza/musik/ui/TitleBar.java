package io.github.eupedroosouza.musik.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Button;
import javafx.scene.layout.Background;
import javafx.scene.layout.Border;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import org.kordamp.ikonli.Ikon;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import org.kordamp.ikonli.javafx.FontIcon;

public class TitleBar extends HBox {

    public TitleBar(Stage stage) {
        final double[] xOffset = {0};
        final double[] yOffset = {0};


        Button minimizeBtn = createActionButton(FontAwesomeSolid.WINDOW_MINIMIZE);
        minimizeBtn.setOnAction(_ -> stage.setIconified(true));

        Button closeBtn = createActionButton(FontAwesomeSolid.TIMES);
        closeBtn.setOnAction(_ -> stage.close());

        this.getChildren().addAll(minimizeBtn, closeBtn);

        this.setBackground(Background.EMPTY);
        this.setAlignment(Pos.CENTER_RIGHT);
        this.setPadding(new Insets(0, 10, 0, 10));

        this.setOnMousePressed(e -> {
            xOffset[0] = e.getSceneX();
            yOffset[0] = e.getSceneY();
        });
        this.setOnMouseDragged(e -> {
            stage.setX(e.getScreenX() - xOffset[0]);
            stage.setY(e.getScreenY() - yOffset[0]);
        });


    }

    private Button createActionButton(Ikon ikon) {
        FontIcon icon = new FontIcon(ikon);
        icon.setIconSize(14);
        icon.setIconColor(Color.WHITE);

        Button btn = new Button();
        btn.setGraphic(icon);
        btn.setBackground(Background.EMPTY);
        btn.setBorder(Border.EMPTY);
        btn.setCursor(Cursor.HAND);
        btn.setFocusTraversable(false);
        btn.setOnMouseEntered(_ -> icon.setIconColor(Color.LIGHTGRAY));
        btn.setOnMouseExited(_ -> icon.setIconColor(Color.WHITE));

        return btn;
    }

}
