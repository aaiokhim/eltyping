package ru.eltyping.app.keys;

/** Команды приложения. Какие клавиши к ним ведут — в {@link KeyMap}. */
public enum Command {
    /** Alt+Пробел или F2: зачитать весь экран. */
    REPEAT_SCREEN,
    /** Alt+Вверх: предыдущая часть инструкции. */
    INSTRUCTION_PREVIOUS,
    /** Alt+Вниз: следующая часть инструкции. */
    INSTRUCTION_NEXT,
    /** F1 (в упражнении Alt+F1): справка по клавишам. */
    HELP,
    /** Alt+Home: главное меню. */
    HOME,
    /** Esc: назад; в упражнении — пауза; в диалоге — отмена. */
    BACK,
    /** Alt+Enter: что осталось набрать в строке (только упражнение). */
    REMAINING,
    /** Alt+F4: закрыть приложение. */
    CLOSE
}
