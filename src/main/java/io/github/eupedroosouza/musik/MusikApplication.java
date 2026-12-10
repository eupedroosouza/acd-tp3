package io.github.eupedroosouza.musik;

import io.github.eupedroosouza.musik.data.UserPreferences;
import io.github.eupedroosouza.musik.service.MusicService;
import io.github.eupedroosouza.musik.service.UserService;
import io.github.eupedroosouza.musik.ui.MainView;
import io.github.eupedroosouza.musik.ui.SetupView;
import javafx.application.Application;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.util.Objects;


public class MusikApplication extends Application {


    static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) throws Exception {
        UserService.INSTANCE.loadPreferences();

        stage.setTitle("Musik");
        stage.getIcons().add(new Image(Objects.requireNonNull(MusikApplication.class.getResourceAsStream("/assets/images/icon.png"), "Icon cannot be loaded")));
        stage.setResizable(false);
        stage.initStyle(StageStyle.UNDECORATED);


        if (UserPreferences.getPreferences().getMusicPath() == null) {
            SetupView.view(stage);
            return;

        }

        MusicService.INSTANCE.loadMusics(UserPreferences.getPreferences().getMusicPath());
        MainView.view(stage);
    }
}
