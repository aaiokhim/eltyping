package ru.eltyping.app.screen;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import ru.eltyping.app.AppContext;
import ru.eltyping.app.keys.Command;
import ru.eltyping.app.nav.BaseScreen;
import ru.eltyping.app.ui.Ui;

/**
 * 1. Вход по электронной почте с кодом из 6 цифр.
 *
 * <p>ЗАГЛУШКА: сервера в альфе нет, поэтому код никуда не отправляется и подходят любые
 * 6 цифр. Открывается при запуске и из настроек («Войти по электронной почте»).
 */
public final class LoginScreen extends BaseScreen {

    private final boolean fromSettings;
    private final TextField email = new TextField();
    private final TextField code = new TextField();
    private final Label codeLabel;
    private final Label alpha;

    /** @param fromSettings открыт из настроек: после входа вернуться туда */
    public LoginScreen(AppContext ctx, boolean fromSettings) {
        super(ctx);
        this.fromSettings = fromSettings;
        setHeader(t.get("login.header"), t.get("login.title"));
        setHint(t.get("login.hint"));

        Label emailLabel = Ui.label(t.get("login.email"), "field-label");
        emailLabel.setLabelFor(email);
        email.setAccessibleText(t.get("login.email"));
        email.setPromptText("anna@example.com");
        email.setOnAction(e -> requestCode());

        Button getCode = new Button(t.get("login.getCode"));
        getCode.setOnAction(e -> requestCode());
        Button skip = new Button(t.get("login.skip"));
        skip.setOnAction(e -> finish());

        codeLabel = Ui.label(t.get("login.code"), "field-label");
        codeLabel.setLabelFor(code);
        code.setAccessibleText(t.get("login.code"));
        code.setPromptText(t.get("login.code.prompt"));
        code.setOnAction(e -> checkCode());
        alpha = Ui.label(t.get("login.alpha"), "note");
        showCode(false);

        content.getChildren().addAll(
            Ui.label(t.get("login.intro"), "lead"),
            emailLabel, email,
            Ui.row(getCode, skip),
            codeLabel, code, alpha,
            Ui.label(t.get("login.note"), "note"));
    }

    @Override
    public void onShow() {
        ctx.settings().account().ifPresent(email::setText);
    }

    @Override
    public void focus() {
        if (code.isVisible()) {
            code.requestFocus();
        } else {
            email.requestFocus();
        }
    }

    @Override
    public String opening() {
        return t.get("login.opening");
    }

    @Override
    protected String description() {
        return t.get("login.intro");
    }

    @Override
    public boolean onCommand(Command command) {
        // До первого запуска в главное меню не попасть; из настроек — можно
        return !fromSettings && command == Command.HOME;
    }

    private void requestCode() {
        String address = email.getText().trim();
        if (!address.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            nav().announce(t.get("login.badEmail"), true);
            email.requestFocus();
            return;
        }
        showCode(true);
        code.clear();
        code.requestFocus();
        nav().announce(t.get("login.codeSent", address), true);
    }

    private void checkCode() {
        if (!code.getText().trim().matches("\\d{6}")) {
            nav().announce(t.get("login.badCode"), true);
            return;
        }
        String address = email.getText().trim();
        ctx.settings().signIn(address);
        nav().announce(t.get("login.done", address), true);
        finish();
    }

    private void finish() {
        if (fromSettings) {
            nav().back();
        } else if (ctx.settings().firstRunDone()) {
            nav().home();
        } else {
            nav().replaceAll(new FirstRunScreen(ctx));
        }
    }

    private void showCode(boolean visible) {
        for (var node : new javafx.scene.Node[] {codeLabel, code, alpha}) {
            node.setVisible(visible);
            node.setManaged(visible);
        }
    }
}
