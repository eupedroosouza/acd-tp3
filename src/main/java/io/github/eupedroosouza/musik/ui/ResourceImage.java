package io.github.eupedroosouza.musik.ui;

import io.github.eupedroosouza.musik.MusikApplication;
import javafx.scene.image.Image;

import java.util.Objects;

public class ResourceImage extends Image {
    public ResourceImage(String resource) {
        super(Objects.requireNonNull(MusikApplication.class.getResourceAsStream(resource), "Cannot load resource: " + resource));
    }
}
