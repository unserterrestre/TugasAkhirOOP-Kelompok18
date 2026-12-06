package com.ProyekPermainanOOP.blockblast.graphics;

import com.ProyekPermainanOOP.blockblast.backend.ApiCallback;
import com.ProyekPermainanOOP.blockblast.backend.BackendFacade;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.Viewport;

import java.nio.charset.StandardCharsets;
import java.util.OptionalInt;
import java.util.function.Supplier;

public final class AccountOverlay implements Disposable {
    private final BackendFacade backend;
    private final Supplier<String> scoreKey;
    private final Stage stage;
    private final Texture pixel;
    private final BitmapFont font = VectorFontFactory.createHudFont();
    private final Label.LabelStyle labelStyle = new Label.LabelStyle(font, Color.WHITE);
    private final TextButton.TextButtonStyle buttonStyle;
    private final TextField.TextFieldStyle fieldStyle;
    private final Table menu = new Table();
    private final Table results = new Table();
    private final Table form = new Table();
    private final Label account = label("");
    private final Label latest = label("");
    private final Label menuStatus = label("");
    private final Label formStatus = label("");
    private final Label saveStatus = label("");
    private final TextButton login;
    private final TextButton register;
    private final TextButton logout;
    private final TextButton retry;
    private final TextField username;
    private TextField password;
    private TextField confirmation;
    private boolean registering;
    private boolean submitting;
    private long latestRequest;
    private String roundOwner;
    private ScoreSubmission submission;

    public AccountOverlay(Viewport viewport, BackendFacade backend, Supplier<String> scoreKey, Runnable returnToMenu) {
        this.backend = backend;
        this.scoreKey = scoreKey;
        stage = new Stage(viewport);
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        pixel = new Texture(pixmap);
        pixmap.dispose();

        font.getData().setScale(1.35f * VectorFontFactory.HUD_BASE_SCALE);
        buttonStyle = new TextButton.TextButtonStyle(drawable(BoardPalette.PANEL_TOP),
                drawable(BoardPalette.PANEL_BOTTOM), null, font);
        buttonStyle.over = drawable(BoardPalette.EMPTY_TOP);
        buttonStyle.fontColor = BoardPalette.GOLD_ACCENT;
        fieldStyle = new TextField.TextFieldStyle(font, Color.WHITE, drawable(BoardPalette.GOLD_ACCENT),
                drawable(BoardPalette.EMPTY_TOP), drawable(BoardPalette.PANEL_BOTTOM));
        fieldStyle.focusedBackground = drawable(BoardPalette.EMPTY_TOP);

        username = field("Username", false);
        login = button("Login", () -> openForm(false));
        register = button("Register", () -> openForm(true));
        logout = button("Logout", this::logout);
        refreshMenu();
        menu.setVisible(false);
        stage.addActor(menu);
        menuStatus.setBounds(85, 70, 550, 38);
        stage.addActor(menuStatus);

        retry = button("Coba Lagi", this::save);
        float cardY = BoardMetrics.GAME_OVER_CARD_Y;
        results.setBounds(85, cardY - 80, 550, 74);
        results.setBackground(drawable(BoardPalette.PANEL_BOTTOM));
        results.add(saveStatus).colspan(2).height(30).row();
        results.add(retry).size(115, 32).padRight(12);
        results.add(button("Menu Utama", returnToMenu)).size(135, 32);
        results.setVisible(false);
        stage.addActor(results);

        form.setBounds(110, 270, 500, 460);
        form.setBackground(drawable(BoardPalette.PANEL_TOP));
        form.setVisible(false);
        stage.addActor(form);

        stage.addListener(new InputListener() {
            @Override
            public boolean keyDown(InputEvent event, int keycode) {
                if (!isFormOpen()) {
                    return false;
                }
                if (keycode == Input.Keys.ESCAPE && !submitting) {
                    closeForm();
                } else if (keycode == Input.Keys.ENTER) {
                    submit();
                }
                return true;
            }
        });
    }

    public Stage input() {
        return stage;
    }

    public boolean isFormOpen() {
        return form.isVisible();
    }

    public void draw(boolean mainMenu, boolean gameOver) {
        menu.setVisible(mainMenu && !isFormOpen());
        menuStatus.setVisible(mainMenu && !isFormOpen());
        results.setVisible(gameOver);
        retry.setVisible(submission != null && submission.failed);
        stage.act(Gdx.graphics.getDeltaTime());
        stage.draw();
    }

    public void startRound() {
        roundOwner = backend.getUsername();
        submission = null;
    }

    public void finishRound(int score) {
        if (roundOwner == null || !roundOwner.equals(backend.getUsername())) {
            saveStatus.setText("Skor tamu tersimpan hanya selama game berjalan.");
            return;
        }

        if (submission != null) {
            return;
        }
        submission = new ScoreSubmission(score, scoreKey.get());
        save();
    }

    private void save() {
        ScoreSubmission pending = submission;
        if (pending == null || pending.sending || pending.saved || !roundOwner.equals(backend.getUsername())) {
            return;
        }
        pending.sending = true;
        pending.failed = false;
        saveStatus.setText("Menyimpan skor...");
        backend.saveScore(pending.score, pending.key, new ApiCallback<>() {
            @Override
            public void onSuccess(Integer score) {
                pending.sending = false;
                pending.saved = true;
                if (submission == pending) {
                    saveStatus.setText("Skor " + score + " berhasil disimpan.");
                }
                refreshLatest();
            }

            @Override
            public void onFailure(String message) {
                if (submission == pending) {
                    pending.sending = false;
                    pending.failed = true;
                    saveStatus.setText(message);
                }
            }
        });
    }

    private void openForm(boolean registering) {
        this.registering = registering;
        form.clearChildren();
        password = field("Password", true);
        confirmation = field("Konfirmasi password", true);
        form.add(label(registering ? "Register" : "Login")).padBottom(18).row();
        addField("Username", username);
        addField("Password", password);
        if (registering) {
            addField("Konfirmasi password", confirmation);
        }
        formStatus.setText("");
        formStatus.setWrap(true);
        form.add(formStatus).width(420).height(54).row();
        Table actions = new Table();
        actions.add(button(registering ? "Daftar" : "Masuk", this::submit)).size(125, 40).padRight(12);
        actions.add(button("Kembali", () -> {
            if (!submitting) {
                closeForm();
            }
        })).size(125, 40);
        form.add(actions);
        form.setVisible(true);
        menu.setVisible(false);
        stage.setKeyboardFocus(username);
    }

    private void addField(String title, TextField field) {
        form.add(label(title)).left().padBottom(4).row();
        form.add(field).width(380).height(42).padBottom(10).row();
    }

    private void closeForm() {
        stage.unfocusAll();
        form.setVisible(false);
        form.clearChildren();
        username.setText("");
        password = null;
        confirmation = null;
    }

    private static boolean isBlank(String value) {
        for (int i = 0; i < value.length(); i++) {
            if (!Character.isWhitespace(value.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    private void submit() {
        if (submitting) {
            return;
        }
        String name = username.getText().trim();
        String secret = password.getText();
        if (!name.matches("[A-Za-z0-9_]{3,40}")) {
            formStatus.setText("Username harus 3-40 karakter (huruf, angka, atau garis bawah).");
            return;
        }
        if (isBlank(secret) || (registering && (secret.length() < 8
                || secret.getBytes(StandardCharsets.UTF_8).length > 72))) {
            formStatus.setText(registering ? "Gunakan minimal 8 karakter."
                    : "Masukkan password.");
            return;
        }
        if (registering && !secret.equals(confirmation.getText())) {
            formStatus.setText("Konfirmasi password harus sama.");
            return;
        }
        replaceSecretFields();
        submitting = true;
        formStatus.setText("Menghubungi server...");
        ApiCallback<String> callback = new ApiCallback<>() {
            @Override
            public void onSuccess(String name) {
                submitting = false;
                closeForm();
                if (registering) {
                    menuStatus.setText("Akun " + name + " berhasil dibuat. Silakan login.");
                } else {
                    refreshMenu();
                    menuStatus.setText("");
                    refreshLatest();
                }
            }

            @Override
            public void onFailure(String message) {
                submitting = false;
                formStatus.setText(message);
                stage.setKeyboardFocus(password);
            }
        };
        if (registering) {
            backend.register(name, secret, callback);
        } else {
            backend.login(name, secret, callback);
        }
    }

    private void refreshLatest() {
        long request = ++latestRequest;
        latest.setText("Mengambil skor terakhir...");
        backend.getLatestScore(new ApiCallback<>() {
            @Override
            public void onSuccess(OptionalInt score) {
                if (request == latestRequest) {
                    latest.setText(score.isPresent() ? "Skor terakhir: " + score.getAsInt()
                            : "Belum ada riwayat skor");
                }
            }

            @Override
            public void onFailure(String message) {
                if (request == latestRequest) {
                    latest.setText(message);
                }
            }
        });
    }

    private void logout() {
        backend.logout();
        startRound();
        latest.setText("");
        refreshMenu();
        menuStatus.setText("Sesi akun telah berakhir.");
    }

    private void refreshMenu() {
        menu.clearChildren();
        String name = backend.getUsername();
        if (name == null) {
            menu.setBounds(MainMenuRenderer.PANEL_X, 655, MainMenuRenderer.PANEL_W, 58);
            menu.add(login).size(115, 34).padRight(10);
            menu.add(register).size(115, 34);
            return;
        }
        menu.setBounds(MainMenuRenderer.BTN_X, MainMenuRenderer.PANEL_Y + 20f, MainMenuRenderer.BTN_W, 62f);
        account.setText("Pemain: " + name);
        account.setEllipsis(true);
        menu.add(account).expandX().fillX().minWidth(0).padRight(12);
        menu.add(logout).size(100, 30).row();
        menu.add(latest).colspan(2).height(24).padTop(4);
    }

    private void replaceSecretFields() {
        // A TextField retains undo history. Replace it to release the submitted value.
        openForm(registering);
    }

    private Label label(String text) {
        Label label = new Label(text, labelStyle);
        label.setAlignment(Align.center);
        return label;
    }

    private TextField field(String hint, boolean masked) {
        TextField field = new TextField("", fieldStyle);
        field.setMaxLength(masked ? 72 : 40);
        field.setMessageText(hint);
        if (masked) {
            field.setPasswordCharacter('*');
            field.setPasswordMode(true);
            field.setOnlyFontChars(false);
        }
        return field;
    }

    private TextButton button(String title, Runnable action) {
        TextButton button = new TextButton(title, buttonStyle);
        button.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                action.run();
            }
        });
        return button;
    }

    private Drawable drawable(Color color) {
        return new TextureRegionDrawable(new TextureRegion(pixel)).tint(color);
    }

    @Override
    public void dispose() {
        backend.logout();
        closeForm();
        stage.dispose();
        pixel.dispose();
        font.dispose();
    }

    private static final class ScoreSubmission {
        private final int score;
        private final String key;
        private boolean sending;
        private boolean failed;
        private boolean saved;

        private ScoreSubmission(int score, String key) {
            this.score = score;
            this.key = key;
        }
    }
}
