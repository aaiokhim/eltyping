package ru.eltyping.app.text;

import java.text.MessageFormat;
import java.util.Locale;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.function.BooleanSupplier;

/**
 * Тексты интерфейса и речи из messages.properties.
 *
 * <p>Обращение зависит от профиля: если у ключа есть вариант с окончанием {@code .child}
 * («Нажми Enter»), для ребёнка берётся он, для взрослого — основной («Нажмите Enter»).
 */
public final class Texts {

    public static final Locale LOCALE = Locale.forLanguageTag("ru");
    private static final String BUNDLE = "ru.eltyping.app.i18n.messages";

    private final ResourceBundle bundle;
    private final BooleanSupplier child;

    public Texts(ResourceBundle bundle, BooleanSupplier child) {
        this.bundle = Objects.requireNonNull(bundle);
        this.child = Objects.requireNonNull(child);
    }

    /** Русские тексты из ресурсов приложения. */
    public static Texts load(BooleanSupplier child) {
        ResourceBundle bundle = ResourceBundle.getBundle(BUNDLE, LOCALE,
            ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_DEFAULT));
        return new Texts(bundle, child);
    }

    /**
     * Текст по ключу. Если переданы значения, они подставляются вместо {0}, {1}…
     * В таких текстах нельзя использовать апостроф: MessageFormat его съедает.
     */
    public String get(String key, Object... args) {
        String k = child.getAsBoolean() && bundle.containsKey(key + ".child") ? key + ".child" : key;
        String pattern = bundle.getString(k);
        return args.length == 0 ? pattern : new MessageFormat(pattern, LOCALE).format(args);
    }

    public boolean has(String key) {
        return bundle.containsKey(key);
    }

    /** Число со словом в нужной форме: «1 символ», «3 символа», «5 символов». */
    public String count(long n, String key) {
        return n + " " + Plural.ru(n, get(key + ".one"), get(key + ".few"), get(key + ".many"));
    }
}
