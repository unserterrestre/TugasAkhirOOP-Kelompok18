package com.ProyekPermainanOOP.blockblast.backend;

import com.badlogic.gdx.Gdx;

import java.util.OptionalInt;

// The game and callbacks use this facade on the LibGDX application thread.
public final class BackendFacade {
    private final AuthApiClient auth;
    private final ScoreApiClient scores;
    private final String apiUrl;

    public BackendFacade(String apiUrl) {
        this.apiUrl = apiUrl;
        ApiTransport transport = new ApiTransport(apiUrl);
        auth = new AuthApiClient(transport);
        scores = new ScoreApiClient(transport);
    }

    private String authorization;
    private String username;
    private long sessionVersion;

    public String getUsername() {
        return username;
    }

    private boolean usesTemporaryAccounts() {
        return apiUrl.isEmpty() && Gdx.app.getType() == com.badlogic.gdx.Application.ApplicationType.WebGL;
    }

    public void register(String username, String password, ApiCallback<String> callback) {
        ApiCallback<String> guarded = forSession(sessionVersion, callback);
        if (usesTemporaryAccounts()) {
            TemporaryAccounts.authenticate(username, password, true, guarded);
        } else {
            auth.register(username, password, guarded);
        }
    }

    public void login(String username, String password, ApiCallback<String> callback) {
        logout();
        boolean temporary = usesTemporaryAccounts();
        String candidate = temporary ? null : AuthApiClient.basicAuthorization(username, password);
        ApiCallback<String> guarded = forSession(sessionVersion, new ApiCallback<>() {
            @Override
            public void onSuccess(String result) {
                authorization = candidate;
                BackendFacade.this.username = result;
                callback.onSuccess(result);
            }

            @Override
            public void onFailure(String message) {
                callback.onFailure(message);
            }
        });
        if (temporary) {
            TemporaryAccounts.authenticate(username, password, false, guarded);
        } else {
            auth.login(candidate, guarded);
        }
    }

    public void logout() {
        sessionVersion++;
        authorization = null;
        username = null;
    }

    public void saveScore(int score, String requestId, ApiCallback<Integer> callback) {
        if (usesTemporaryAccounts() && username != null) {
            try {
                TemporaryAccounts.saveScore(username, score);
            } catch (RuntimeException unavailable) {
                callback.onFailure("Skor gagal disimpan di browser.");
                return;
            }
            callback.onSuccess(score);
            return;
        }
        if (requireLogin(callback)) {
            scores.saveScore(authorization, score, requestId, forSession(sessionVersion, callback));
        }
    }

    public void getLatestScore(ApiCallback<OptionalInt> callback) {
        if (usesTemporaryAccounts() && username != null) {
            int score;
            try {
                score = TemporaryAccounts.getLatestScore(username);
            } catch (RuntimeException unavailable) {
                callback.onFailure("Skor lokal tidak bisa dibaca.");
                return;
            }
            callback.onSuccess(score < 0 ? OptionalInt.empty() : OptionalInt.of(score));
            return;
        }
        if (requireLogin(callback)) {
            scores.getLatestScore(authorization, forSession(sessionVersion, callback));
        }
    }

    private boolean requireLogin(ApiCallback<?> callback) {
        if (authorization != null) {
            return true;
        }
        callback.onFailure("Silakan login terlebih dahulu.");
        return false;
    }

    private <T> ApiCallback<T> forSession(long version, ApiCallback<T> callback) {
        return new ApiCallback<>() {
            @Override
            public void onSuccess(T result) {
                if (version == sessionVersion) {
                    callback.onSuccess(result);
                }
            }

            @Override
            public void onFailure(String message) {
                if (version == sessionVersion) {
                    callback.onFailure(message);
                }
            }
        };
    }
}
