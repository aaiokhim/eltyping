package ru.eltyping.app.ui;

import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/** Небольшие помощники для разметки экранов. Оформление — в theme.css. */
public final class Ui {

    private Ui() {
    }

    public static Label label(String text, String... styleClasses) {
        Label l = new Label(text);
        l.setWrapText(true);
        l.getStyleClass().addAll(styleClasses);
        return l;
    }

    /** Заголовок раздела внутри экрана: «Текущие», «Обучение». */
    public static Label section(String text) {
        return label(text, "section");
    }

    /**
     * Карточка показателя на экранах итогов: «Скорость», «118 зн/мин», «▲ на 9 быстрее прошлой».
     * Смысл передаётся стрелкой и словами, цвет только дополняет.
     */
    public static VBox metric(String name, String value, String note) {
        VBox box = new VBox(label(name, "metric-name"), label(value, "metric-value"), label(note, "metric-note"));
        box.getStyleClass().add("metric");
        return box;
    }

    public static HBox row(javafx.scene.Node... nodes) {
        HBox box = new HBox(nodes);
        box.getStyleClass().add("row");
        return box;
    }
}
