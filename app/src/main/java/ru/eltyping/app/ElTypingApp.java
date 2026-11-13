package ru.eltyping.app;

import java.util.Locale;
import java.util.ResourceBundle;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.stage.Stage;

import ru.eltyping.app.screen.ExerciseScreen;
import ru.eltyping.app.speech.Announcer;
import ru.eltyping.app.speech.ConsoleAnnouncer;
import ru.eltyping.app.speech.TolkAnnouncer;

public class ElTypingApp extends Application {

    private TolkAnnouncer tolkAnnouncer;

    public static void main(String[] args) {
        launch(ElTypingApp.class, args);
    }

    @Override
    public void start(Stage stage) {
        ResourceBundle text = ResourceBundle.getBundle(
            "ru.eltyping.app.i18n.messages",
            Locale.forLanguageTag("ru")
        );

        Announcer announcer;

        if (Boolean.getBoolean("eltyping.tolk")) {
            tolkAnnouncer = new TolkAnnouncer();
            announcer = tolkAnnouncer;
        } else {
            announcer = new ConsoleAnnouncer();
        }

        ExerciseScreen screen = new ExerciseScreen(
            text,
            announcer,
            text.getString("prototype.task"),
            Platform::exit
        );

        Scene scene = new Scene(screen.root(), 900, 560);

        scene.getStylesheets().add(
            getClass().getResource("css/theme.css")
                .toExternalForm()
        );

        screen.install(scene);

        stage.setTitle(text.getString("app.title"));
        stage.setScene(scene);
        stage.show();

        screen.start();
    }

    @Override
    public void stop() {
        if (tolkAnnouncer != null) {
            tolkAnnouncer.close();
        }
    }
}
