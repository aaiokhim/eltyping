package ru.eltyping.app;

import java.util.ResourceBundle;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/** Пустое окно для проверки сборки: заголовок, фокус на тексте, выход по Esc. */
public class ElTypingApp extends Application {

    public static void main(String[] args) {
        launch(ElTypingApp.class, args);
    }

    @Override
    public void start(Stage stage) {
        ResourceBundle text = ResourceBundle.getBundle("ru.eltyping.app.i18n.messages");

        Label welcome = new Label(text.getString("welcome"));
        welcome.setFocusTraversable(true);
        welcome.setAccessibleText(text.getString("welcome"));

        VBox root = new VBox(welcome);
        root.getStyleClass().add("root-pane");

        Scene scene = new Scene(root, 800, 500);
        scene.getStylesheets().add(getClass().getResource("css/theme.css").toExternalForm());
        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                Platform.exit();
            }
        });

        stage.setTitle(text.getString("app.title"));
        stage.setScene(scene);
        stage.show();
        welcome.requestFocus();
    }
}
