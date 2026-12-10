package io.github.eupedroosouza.musik.ui;

import io.github.eupedroosouza.musik.util.Colors;
import javafx.scene.paint.Color;
import org.kordamp.ikonli.Ikon;
import org.kordamp.ikonli.javafx.FontIcon;

public class DefaultIcon extends FontIcon {

    public DefaultIcon() {

        this.configure();
    }

    public DefaultIcon(String iconCode) {
        super(iconCode);

        this.configure();
    }

    public DefaultIcon(Ikon iconCode) {
        super(iconCode);
        this.configure();
    }

    private void configure() {
        this.setIconSize(14);
        this.setIconColor(Colors.DARK_SURFACE);
    }

    public DefaultIcon setColor(Color color) {
        this.setIconColor(color);
        return this;
    }
}
