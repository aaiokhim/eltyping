package ru.eltyping.app.nav;

import java.util.StringJoiner;

import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Labeled;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import ru.eltyping.app.AppContext;
import ru.eltyping.app.text.Texts;

/**
 * Общий вид экрана по макетам: шапка (путь и заголовок), содержимое, подсказка клавиш внизу.
 */
public abstract class BaseScreen implements Screen {

    protected final AppContext ctx;
    protected final Texts t;
    protected final VBox content = new VBox();

    private final Label crumb = new Label();
    private final Label title = new Label();
    private final Label hint = new Label();
    private final BorderPane root = new BorderPane();

    protected BaseScreen(AppContext ctx) {
        this.ctx = ctx;
        this.t = ctx.texts();
        crumb.getStyleClass().add("crumb");
        title.getStyleClass().add("screen-title");
        hint.getStyleClass().add("hint");
        hint.setWrapText(true);
        content.getStyleClass().add("content");
        VBox top = new VBox(crumb, title);
        top.getStyleClass().add("header");
        root.setTop(top);
        root.setCenter(content);
        root.setBottom(hint);
        root.getStyleClass().add("screen");
    }

    protected Navigator nav() {
        return ctx.navigator();
    }

    protected void setHeader(String crumbText, String titleText) {
        crumb.setText(crumbText);
        title.setText(titleText);
    }

    protected void setHint(String text) {
        hint.setText(text);
    }

    protected String titleText() {
        return title.getText();
    }

    @Override
    public Parent root() {
        return root;
    }

    /** Что ещё сказать о экране в полном повторе, кроме заголовка, фокуса и клавиш. */
    protected String description() {
        return null;
    }

    @Override
    public String fullText() {
        StringJoiner j = new StringJoiner(" ");
        j.add(titleText() + ".");
        String d = description();
        if (d != null && !d.isBlank()) {
            j.add(d);
        }
        String focused = focusedText();
        if (focused != null && !focused.isBlank()) {
            j.add(t.get("screen.focus", focused));
        }
        j.add(hint.getText() + ".");
        return j.toString();
    }

    /** Текст элемента в фокусе: выбранный пункт списка, поле ввода, кнопка. */
    private String focusedText() {
        Scene scene = root.getScene();
        Node owner = scene == null ? null : scene.getFocusOwner();
        if (owner instanceof ListView<?> list) {
            Object item = list.getSelectionModel().getSelectedItem();
            return item == null ? list.getAccessibleText() : String.valueOf(item);
        }
        if (owner instanceof TextField field) {
            String name = field.getAccessibleText() != null ? field.getAccessibleText() : field.getPromptText();
            return field.getText().isEmpty() ? name : name + ": " + field.getText();
        }
        if (owner instanceof Labeled labeled) {
            return labeled.getAccessibleText() != null ? labeled.getAccessibleText() : labeled.getText();
        }
        return null;
    }
}
