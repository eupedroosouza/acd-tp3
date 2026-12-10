package io.github.eupedroosouza.musik.util;

import javafx.scene.control.Alert;

public class AlertUtil {

    public static void fatal(String message) {
        Alert errorAlert = new Alert(Alert.AlertType.ERROR);
        errorAlert.setHeaderText("Ocorreu um erro na execução do programa:");
        errorAlert.setContentText(message);
        errorAlert.showAndWait();
    }

    public static void fatal(Throwable throwable) {
        Alert errorAlert = new Alert(Alert.AlertType.ERROR);
        errorAlert.setHeaderText("Ocorreu um erro na execução do programa:");
        errorAlert.setContentText(throwable.getMessage());
        errorAlert.showAndWait();
    }

}

