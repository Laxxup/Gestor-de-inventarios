package u4.tapproyecto2026.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.image.Image;

import java.awt.*;
import java.io.IOException;

public class WindowManager {

    public static void openWindow(String fxml, String title) throws IOException {

        FXMLLoader loader = new FXMLLoader(
                WindowManager.class.getResource("/u4/tapproyecto2026/" + fxml)
        );

        Parent root = loader.load();

        Scene scene = new Scene(root);

        scene.getStylesheets().add(
                WindowManager.class.getResource("/u4/tapproyecto2026/styles/app.css")
                        .toExternalForm()
        );

        Stage stage = new Stage();

        stage.setTitle(title);

        var resource = WindowManager.class.getResource("/u4/tapproyecto2026/logo.jpeg");

        if (resource != null) {
            stage.getIcons().add(new Image(resource.toExternalForm()));
        }

        stage.setScene(scene);
        stage.show();
    }

    public static void switchWindow(
            Node currentNode,
            String fxml,
            String title
    ) throws IOException {

        FXMLLoader loader = new FXMLLoader(
                WindowManager.class.getResource("/u4/tapproyecto2026/" + fxml)
        );

        Parent root = loader.load();

        Scene scene = new Scene(root);

        scene.getStylesheets().add(
                WindowManager.class.getResource(
                        "/u4/tapproyecto2026/styles/app.css"
                ).toExternalForm()
        );

        Stage stage = new Stage();

        var resource = WindowManager.class.getResource(
                "/u4/tapproyecto2026/logo.jpeg"
        );

        if (resource != null) {
            stage.getIcons().add(new Image(resource.toExternalForm()));
        }

        stage.setTitle(title);
        stage.setScene(scene);
        stage.show();

        // cerrar actual
        Stage currentStage =
                (Stage) currentNode.getScene().getWindow();

        currentStage.close();
    }
}