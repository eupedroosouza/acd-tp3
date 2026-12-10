package io.github.eupedroosouza.musik.ui;

import io.github.eupedroosouza.musik.MusikApplication;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.util.Objects;

public class ResourceImageView extends ImageView {


    public ResourceImageView(String resource) {
        Image image = new Image(Objects.requireNonNull(MusikApplication.class.getResourceAsStream(resource), "Cannot load resource: " + resource));
        this.setImage(image);
    }


}
