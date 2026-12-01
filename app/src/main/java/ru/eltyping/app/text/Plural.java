package ru.eltyping.app.text;

/** Форма слова после числа по правилам русского языка. */
public final class Plural {

    private Plural() {
    }

    /** @return one для 1, 21…; few для 2–4, 22–24…; many для 0, 5–20, 25… */
    public static String ru(long n, String one, String few, String many) {
        long abs = Math.abs(n);
        long last2 = abs % 100;
        long last = abs % 10;
        if (last2 >= 11 && last2 <= 14) {
            return many;
        }
        if (last == 1) {
            return one;
        }
        if (last >= 2 && last <= 4) {
            return few;
        }
        return many;
    }
}
