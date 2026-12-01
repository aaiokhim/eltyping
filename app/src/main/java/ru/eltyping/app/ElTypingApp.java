package ru.eltyping.app;

import javafx.application.Application;
import javafx.stage.Stage;
import ru.eltyping.app.nav.Navigator;
import ru.eltyping.app.screen.LoginScreen;
import ru.eltyping.app.settings.Settings;
import ru.eltyping.app.speech.Announcer;
import ru.eltyping.app.speech.ConsoleAnnouncer;
import ru.eltyping.app.speech.SwitchableAnnouncer;
import ru.eltyping.app.speech.TolkAnnouncer;
import ru.eltyping.app.text.Texts;
import ru.eltyping.core.result.InMemoryResultRepository;
import ru.eltyping.core.settings.InMemorySettingsRepository;
import ru.eltyping.core.stub.SampleCourses;

/**
 * ElTyping. Пока ядро держит данные в памяти (заглушки этапа 1): курсы — из SampleCourses,
 * результаты и настройки сбрасываются при перезапуске.
 *
 * <p>Речь: с {@code -Deltyping.tolk=true} (на Windows ставится автоматически в gradlew :app:run)
 * сообщения уходят через Tolk в скринридер, иначе печатаются в консоль.
 */
public class ElTypingApp extends Application {

    private TolkAnnouncer tolkAnnouncer;

    public static void main(String[] args) {
        launch(ElTypingApp.class, args);
    }

    @Override
    public void start(Stage stage) {
        Settings settings = new Settings(new InMemorySettingsRepository());
        Texts texts = Texts.load(settings::child);

        Announcer target;
        if (Boolean.getBoolean("eltyping.tolk")) {
            tolkAnnouncer = new TolkAnnouncer();
            target = tolkAnnouncer;
        } else {
            target = new ConsoleAnnouncer();
        }

        AppContext ctx = new AppContext(settings, texts, new SwitchableAnnouncer(target, settings::speechOn),
            SampleCourses.repository(), new InMemoryResultRepository());
        Navigator navigator = new Navigator(ctx, stage);
        ctx.setNavigator(navigator);

        stage.setTitle(texts.get("app.title"));
        stage.setScene(navigator.scene());
        // На весь экран: при крупном тексте экранам нужно всё место
        stage.setMaximized(true);
        stage.show();
        navigator.replaceAll(new LoginScreen(ctx, false));
    }

    @Override
    public void stop() {
        if (tolkAnnouncer != null) {
            tolkAnnouncer.close();
        }
    }
}
