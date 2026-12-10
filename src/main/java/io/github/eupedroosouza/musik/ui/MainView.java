package io.github.eupedroosouza.musik.ui;

import com.mpatric.mp3agic.ID3v2;
import com.mpatric.mp3agic.Mp3File;
import io.github.eupedroosouza.musik.data.LoadedMusic;
import io.github.eupedroosouza.musik.data.UserPreferences;
import io.github.eupedroosouza.musik.service.MusicService;
import io.github.eupedroosouza.musik.service.UserService;
import io.github.eupedroosouza.musik.util.AlertUtil;
import io.github.eupedroosouza.musik.util.Colors;
import io.github.eupedroosouza.musik.util.Util;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;

import java.io.ByteArrayInputStream;
import java.util.prefs.BackingStoreException;
import java.util.stream.Stream;

public class MainView extends BorderPane {

    private final Stage stage;

    // finder/musics - left
    private final VBox musicsBox;

    // player - right
    private final Image defaultNoMusicImage;
    private final ImageView musicImageView;
    private final Label musicLabel;
    private final ProgressBar musicProgressBar;
    private final Label currentTimeLabel;
    private final Label timeLabel;
    private final Button playButton;


    private LoadedMusic playingMusic = null;
    private MediaPlayer mediaPlayer = null;
    private boolean playing = false;

    public MainView(Stage stage) {
        this.stage = stage;
        this.setTop(new TitleBar(stage));
        this.setBackground(Background.fill(Colors.DARK));

        VBox root = new VBox();
        this.setCenter(root);

        HBox logoBox = new HBox();
        logoBox.setAlignment(Pos.CENTER);
        ImageView logoImageView = new ResourceImageView("/assets/images/logo_musik.png");
        logoImageView.setFitWidth(120);
        logoImageView.setPreserveRatio(true);
        logoImageView.setSmooth(true);
        logoBox.getChildren().add(logoImageView);
        root.getChildren().add(logoBox);

        VBox left = new VBox(20);
        left.setPadding(new Insets(20));
        left.setMaxWidth(Double.MAX_VALUE);

        HBox searchBox = new HBox(10);
        searchBox.setAlignment(Pos.CENTER_LEFT);
        searchBox.setBackground(new Background(new BackgroundFill(Colors.DARK_SURFACE, new CornerRadii(8), Insets.EMPTY)));
        searchBox.setPadding(new Insets(10, 15, 10, 15));
        searchBox.getChildren().add(new DefaultIcon(FontAwesomeSolid.SEARCH).setColor(Color.WHITE));
        TextField searchField = new TextField();
        searchField.setPromptText("Pesquisar...");
        searchField.setBackground(Background.EMPTY);
        searchField.setBorder(Border.EMPTY);
        searchField.setPadding(Insets.EMPTY);
        searchField.setStyle("-fx-text-fill: white; -fx-prompt-text-fill: #888888;");
        searchField.textProperty().addListener((_, _, newValue) -> {
            queryMusics(newValue);
        });
        HBox.setHgrow(searchField, Priority.ALWAYS);
        searchBox.getChildren().add(searchField);
        left.getChildren().add(searchBox);

        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setBackground(Background.EMPTY);
        scrollPane.fitToWidthProperty().set(true);
        scrollPane.fitToHeightProperty().set(true);
        scrollPane.pannableProperty().set(true);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        this.musicsBox = new VBox(5);
        scrollPane.setContent(musicsBox);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        scrollPane.setPrefWidth(600);

        left.getChildren().add(scrollPane);


        VBox right = new VBox(20);
        right.setMaxWidth(Double.MAX_VALUE);
        right.setMaxHeight(Double.MAX_VALUE);
        right.setAlignment(Pos.CENTER);

        this.defaultNoMusicImage = new ResourceImage("/assets/images/sem_imagem.png");
        this.musicImageView = new ImageView(this.defaultNoMusicImage);
        musicImageView.setFitWidth(200);
        musicImageView.setPreserveRatio(true);
        musicImageView.setSmooth(true);
        right.getChildren().add(musicImageView);

        HBox musicLabelBox = new HBox();
        musicLabelBox.setMaxWidth(240);
        musicLabelBox.setAlignment(Pos.CENTER);
        musicLabel = new Label("Indefinido");
        musicLabel.setMaxWidth(240);
        musicLabel.setTextFill(Color.WHITE);
        musicLabel.setTextAlignment(TextAlignment.CENTER);
        musicLabelBox.getChildren().add(musicLabel);
        right.getChildren().add(musicLabelBox);

        HBox musicProgressBox = new HBox(10);
        musicProgressBox.setAlignment(Pos.CENTER);

        currentTimeLabel = new Label(Util.formatSeconds(0));
        currentTimeLabel.setTextFill(Color.WHITE);
        musicProgressBox.getChildren().add(currentTimeLabel);
        this.musicProgressBar = new ProgressBar(0);
        musicProgressBar.setMinWidth(220);
        musicProgressBar.setStyle(
                "-fx-accent: #ffffff; -fx-control-inner-background: #242424; -fx-text-box-border: transparent; " +
                        "-fx-shadow-highlight-color: transparent; -fx-box-border: transparent;"
        );
        musicProgressBar.setCursor(Cursor.HAND);

        EventHandler<MouseEvent> seekHandler = event -> {
            if (mediaPlayer == null || playingMusic == null) {
                return;
            }

            Duration total = Duration.millis(playingMusic.mp3().getLengthInMilliseconds());
            if (total.toMillis() > 0) {
                double progress = Math.clamp(event.getX() / musicProgressBar.getWidth(), 0.0, 1.0);
                mediaPlayer.seek(total.multiply(progress));
            }
        };

        musicProgressBar.setOnMousePressed(seekHandler);
        musicProgressBar.setOnMouseDragged(seekHandler);
        musicProgressBox.getChildren().add(musicProgressBar);
        timeLabel = new Label(Util.formatSeconds(0));
        timeLabel.setTextFill(Color.WHITE);
        musicProgressBox.getChildren().add(timeLabel);
        right.getChildren().add(musicProgressBox);

        HBox musicActionsBox = new HBox(10);
        musicActionsBox.setAlignment(Pos.CENTER);
        Button backBtn = new DefaultButton("", new DefaultIcon(FontAwesomeSolid.FAST_BACKWARD));
        backBtn.setOnAction(_ -> {
            if (mediaPlayer == null || playingMusic == null) {
                return;
            }
            mediaPlayer.seek(Duration.seconds(0));
        });
        musicActionsBox.getChildren().add(backBtn);
        this.playButton = new DefaultButton("", new DefaultIcon(FontAwesomeSolid.PLAY));
        playButton.setOnAction(e -> playPause());
        musicActionsBox.getChildren().add(playButton);
        right.getChildren().add(musicActionsBox);

        HBox.setHgrow(left, Priority.ALWAYS);
        HBox.setHgrow(right, Priority.ALWAYS);

        HBox h = new HBox(left, right);
        VBox.setVgrow(h, Priority.ALWAYS);
        root.getChildren().add(h);

        playBtnAction();
        this.queryMusics(null);

        HBox bottom = new HBox();
        bottom.setPadding(new Insets(10));
        bottom.setAlignment(Pos.CENTER_RIGHT);
        Button redefineButton = new DefaultButton("", new DefaultIcon(FontAwesomeSolid.FOLDER));
        redefineButton.setOnAction(_ -> {
            close();
            UserPreferences.getPreferences().setMusicPath(null);
            try {
                UserService.INSTANCE.savePreferences();
            } catch (BackingStoreException ex) {
                AlertUtil.fatal(ex);
                return;
            }
            SetupView.view(stage);

        });
        bottom.getChildren().add(redefineButton);

        this.setBottom(bottom);
    }

    private void queryMusics(String query) {
        musicsBox.getChildren().clear();
        for (LoadedMusic loadedMusic : MusicService.INSTANCE.findMusic(query)) {
            Label musicLabel = new Label(loadedMusic.artist() + " - " + loadedMusic.title());
            HBox.setHgrow(musicLabel, Priority.ALWAYS);
            musicLabel.setCursor(Cursor.HAND);
            musicLabel.setPadding(new Insets(2));
            musicLabel.setBackground(Background.EMPTY);
            musicLabel.setOnMouseClicked(mouseEvent -> {
                playMusic(musicLabel, loadedMusic);
            });
            musicsBox.getChildren().add(musicLabel);
        }
    }

    private void playMusic(Label label, LoadedMusic music) {
        if (playingMusic != null && mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer = null;
            playingMusic = null;
            playing = false;
        }

        Media media = new Media(music.path().toUri().toString());
        this.mediaPlayer = new MediaPlayer(media);
        this.mediaPlayer.setVolume(1.0);
        this.mediaPlayer.setCycleCount(MediaPlayer.INDEFINITE);
        this.mediaPlayer.currentTimeProperty().addListener((_, oldTime, newTime) -> {
            long oldSeconds = (long) oldTime.toSeconds();
            long newSecond = (long) newTime.toSeconds();

            if (playingMusic != null) {
                double progress = newTime.toMillis() / playingMusic.mp3().getLengthInMilliseconds();
                musicProgressBar.setProgress(progress);
            }

            if (oldSeconds != newSecond) {
                currentTimeLabel.setText(Util.formatSeconds(newSecond));
            }
        });
        this.musicLabel.setText(music.artist() + " - " + music.title());
        this.playingMusic = music;

        Mp3File mp3 = music.mp3();
        if (mp3.hasId3v2Tag()) {
            ID3v2 tag = mp3.getId3v2Tag();
            byte[] img = tag.getAlbumImage();
            if (img != null) {
                musicImageView.setImage(new Image(new ByteArrayInputStream(img)));
            } else {
                musicImageView.setImage(defaultNoMusicImage);
            }
        } else {
            musicImageView.setImage(defaultNoMusicImage);
        }
        timeLabel.setText(Util.formatSeconds(mp3.getLengthInSeconds()));

        playPause();
    }

    private void playPause() {
        if (playingMusic == null || mediaPlayer == null) {
            return;
        }
        if (playing) {
            mediaPlayer.pause();
            playing = false;
        } else {
            mediaPlayer.play();
            playing = true;
        }
        playBtnAction();
    }

    private void playBtnAction() {
        if (playing) {
            playButton.setGraphic(new DefaultIcon(FontAwesomeSolid.PAUSE));
        } else {
            playButton.setGraphic(new DefaultIcon(FontAwesomeSolid.PLAY));
        }
    }

    private void close() {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer = null;
        }
    }

    public static void view(Stage stage) {
        Scene scene = new Scene(new MainView(stage), 1024, 520);
        stage.setScene(scene);
        stage.show();
    }
}
