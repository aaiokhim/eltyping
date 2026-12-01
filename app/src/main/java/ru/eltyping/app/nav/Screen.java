package ru.eltyping.app.nav;

import javafx.scene.Parent;
import ru.eltyping.app.exercise.InstructionReader;
import ru.eltyping.app.keys.Command;
import ru.eltyping.core.model.KeyInput;

/** Экран приложения. Показывает и переключает экраны {@link Navigator}. */
public interface Screen {

    Parent root();

    /** Экран показан (в том числе при возврате назад): обновить данные. */
    void onShow();

    /** Экран скрыт: другой экран открыт поверх или вместо него. */
    default void onHide() {
    }

    /** Поставить фокус на главный элемент экрана. */
    void focus();

    /** Что отправить в скринридер при открытии, в очередь; null — ничего. */
    String opening();

    /** Alt+Пробел: весь экран — название, описание, где фокус, какие клавиши работают. */
    String fullText();

    /** Инструкция по частям для Alt+Вверх и Alt+Вниз; null — на экране её нет. */
    default InstructionReader instruction() {
        return null;
    }

    /** Экран сам принимает все нажатия как ввод (упражнение). */
    default boolean capturesTyping() {
        return false;
    }

    /** Нажатие, которое не оказалось командой (только если {@link #capturesTyping()}). */
    default void onTyping(KeyInput in) {
    }

    /**
     * Команда для этого экрана. Вернуть true, если экран обработал её сам;
     * иначе Navigator выполнит действие по умолчанию.
     */
    default boolean onCommand(Command command) {
        return false;
    }

    /**
     * Предупреждение перед уходом по Alt+Home или Alt+F4 («Попытка не сохранится»);
     * null — уходить без вопроса.
     */
    default String leaveWarning(Command command) {
        return null;
    }
}
