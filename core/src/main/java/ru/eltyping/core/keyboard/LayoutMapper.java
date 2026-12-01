package ru.eltyping.core.keyboard;

/**
 * Соответствие русской ЙЦУКЕН и английской QWERTY (США) по физическим клавишам.
 * Нужно, чтобы отличить «нажата не та клавиша» от «клавиша верная, но включена другая раскладка».
 */
public final class LayoutMapper {

    private static final String RU = "ёйцукенгшщзхъфывапролджэячсмитьбю."
        + "ЁЙЦУКЕНГШЩЗХЪФЫВАПРОЛДЖЭЯЧСМИТЬБЮ,";
    private static final String EN = "`qwertyuiop[]asdfghjkl;'zxcvbnm,./"
        + "~QWERTYUIOP{}ASDFGHJKL:\"ZXCVBNM<>?";

    private LayoutMapper() {
    }

    /** Тот же символ на той же клавише в другой раскладке; null, если соответствия нет. */
    public static String onOtherLayout(String character) {
        if (character == null || character.length() != 1) {
            return null;
        }
        char c = character.charAt(0);
        int i = RU.indexOf(c);
        if (i >= 0) {
            return String.valueOf(EN.charAt(i));
        }
        i = EN.indexOf(c);
        return i >= 0 ? String.valueOf(RU.charAt(i)) : null;
    }

    /** Набранный символ стоит на той же клавише, что и ожидаемый, но в другой раскладке. */
    public static boolean isOtherLayout(String expected, String actual) {
        return actual != null && !actual.equals(expected) && actual.equals(onOtherLayout(expected));
    }
}
