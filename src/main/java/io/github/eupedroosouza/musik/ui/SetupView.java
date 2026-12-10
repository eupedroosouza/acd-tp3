package io.github.eupedroosouza.musik.ui;

import io.github.eupedroosouza.musik.service.MusicService;
import io.github.eupedroosouza.musik.service.UserService;
import io.github.eupedroosouza.musik.util.AlertUtil;
import io.github.eupedroosouza.musik.data.UserPreferences;
import io.github.eupedroosouza.musik.util.Colors;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.DirectoryChooser;
import javafx.stage.Stage;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import org.kordamp.ikonli.javafx.FontIcon;

import java.io.File;
import java.nio.file.Path;
import java.util.Objects;
import java.util.prefs.BackingStoreException;

public class SetupView extends BorderPane {

    private final Stage stage;

    private final Label pathLabel;
    private Path directory;

    public SetupView(Stage stage) {
        this.stage = stage;
        this.setTop(new TitleBar(stage));
        this.setBackground(Background.fill(Colors.DARK));

        VBox root = new VBox();
        this.setCenter(root);
        root.setSpacing(15);
        root.setPadding(new Insets(20));

        ImageView logoImageView = new ResourceImageView("/assets/images/logo_musik.png");
        logoImageView.setFitWidth(120);
        logoImageView.setPreserveRatio(true);
        logoImageView.setSmooth(true);
        VBox logoBox = new VBox(logoImageView);
        logoBox.setAlignment(Pos.CENTER);

        Label message = new Label("Seja bem-vindo ao Musik! Nos leve até as suas músicas, selecione um caminho para fazer a varredura.");
        message.setTextFill(Color.WHITE);
        message.setWrapText(true);

        HBox selBox = new HBox();
        selBox.setAlignment(Pos.CENTER_LEFT);
        selBox.setSpacing(10);
        HBox pathCard = new HBox();
        pathCard.setAlignment(Pos.CENTER);

        FontIcon pathIcon = new FontIcon(FontAwesomeSolid.FOLDER_OPEN);
        pathIcon.setIconSize(14);
        pathIcon.setIconColor(Color.WHITE);
        pathCard.getChildren().add(pathIcon);

        pathCard.setBackground(Background.fill(Colors.DARK_SURFACE));
        pathCard.setPadding(new Insets(10));
        pathLabel = new Label("Indefinido");
        pathLabel.setTextFill(Color.WHITE);
        pathLabel.setBackground(Background.EMPTY);
        pathLabel.setPadding(new Insets(4));
        pathCard.getChildren().add(pathLabel);

        Button selBtn = new DefaultButton("", new DefaultIcon(FontAwesomeSolid.FOLDER_PLUS));
        selBtn.setOnAction(_ -> chosePath());
        selBox.getChildren().add(pathCard);
        selBox.getChildren().add(selBtn);
        HBox.setHgrow(selBox, Priority.ALWAYS);


        HBox continueBox = new HBox();
        continueBox.setAlignment(Pos.CENTER);
        Button continueBtn = new DefaultButton("Continuar");
        continueBtn.setOnAction(e -> continueAction());
        continueBox.getChildren().add(continueBtn);

        root.getChildren().add(logoBox);
        root.getChildren().add(message);
        root.getChildren().add(selBox);
        root.getChildren().add(continueBox);
    }

    private void chosePath() {
        DirectoryChooser chooser = new DirectoryChooser();
        chooser.setTitle("Selecionar caminho para fazer a varredura");

        File file = chooser.showDialog(stage);
        if (file != null) {
            directory = file.toPath().toAbsolutePath().normalize();
            pathLabel.setText(directory.toString());
        }
    }

    private void continueAction() {
        if (directory != null) {
            UserPreferences.getPreferences().setMusicPath(directory);
            try {
                UserService.INSTANCE.savePreferences();
            } catch (BackingStoreException ex) {
                AlertUtil.fatal(ex);
                return;
            }
            MusicService.INSTANCE.loadMusics(directory);
            MainView.view(stage);
        }
    }

    public static void view(Stage stage) {
        Scene scene = new Scene(new SetupView(stage), 380, 300);
        stage.setScene(scene);
        stage.show();
    }
}
