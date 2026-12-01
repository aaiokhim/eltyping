package ru.eltyping.app.ui;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.DoubleSupplier;

import javafx.scene.control.ListView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;

/**
 * Список пунктов («Элемент выбора» на макетах). Стрелки, Home и End — стандартные для
 * ListView; Enter или двойной щелчок выбирают пункт. Текст пункта — его toString():
 * его же видит пользователь и читает скринридер («Мои курсы, 2 из 5»).
 */
public final class ChoiceList<T> {

    private final ListView<T> list = new ListView<>();
    private final DoubleSupplier cellHeight;

    /**
     * @param cellHeight высота строки для текущего размера текста
     * @param onChoose   что делать по Enter на пункте
     */
    public ChoiceList(DoubleSupplier cellHeight, Consumer<T> onChoose) {
        this.cellHeight = cellHeight;
        list.getStyleClass().add("choice-list");
        // Фильтр, а не обработчик: стандартное поведение ListView не успеет забрать Enter себе
        list.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == KeyCode.ENTER && !e.isAltDown()) {
                T item = selected();
                if (item != null) {
                    e.consume();
                    onChoose.accept(item);
                }
            }
        });
        list.addEventHandler(MouseEvent.MOUSE_CLICKED, e -> {
            if (e.getClickCount() == 2 && selected() != null) {
                onChoose.accept(selected());
            }
        });
    }

    public ListView<T> view() {
        return list;
    }

    /** Заменить пункты; выделение остаётся на том же месте, если оно есть. */
    public void setItems(List<T> items) {
        int keep = list.getSelectionModel().getSelectedIndex();
        list.getItems().setAll(items);
        double cell = cellHeight.getAsDouble();
        list.setFixedCellSize(cell);
        list.setPrefHeight(Math.max(1, items.size()) * cell + 4);
        list.setMinHeight(Math.min(items.size(), 3) * cell + 4);
        if (!items.isEmpty()) {
            select(keep >= 0 && keep < items.size() ? keep : 0);
        }
    }

    /** Заменить один пункт, не сбивая выделение (значение настройки изменилось). */
    public void replace(int index, T item) {
        list.getItems().set(index, item);
        select(index);
    }

    public void select(int index) {
        list.getSelectionModel().select(index);
        list.getFocusModel().focus(index);
        list.scrollTo(index);
    }

    public T selected() {
        return list.getSelectionModel().getSelectedItem();
    }

    public int selectedIndex() {
        return list.getSelectionModel().getSelectedIndex();
    }

    public boolean isEmpty() {
        return list.getItems().isEmpty();
    }

    public void focus() {
        list.requestFocus();
        if (selectedIndex() < 0 && !isEmpty()) {
            select(0);
        }
    }

    /** Название списка для скринридера, например «Текущие». */
    public void setName(String name) {
        list.setAccessibleText(name);
    }

    public void setVisible(boolean visible) {
        list.setVisible(visible);
        list.setManaged(visible);
    }
}
