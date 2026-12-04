package com.ProyekPermainanOOP.blockblast.backend;

import java.util.OptionalInt;
import java.util.UUID;

// The game and callbacks use this facade on the LibGDX application thread.
public final class BackendFacade {
    private final ApiTransport transport = new ApiTransport();
    private final AuthApiClient auth = new AuthApiClient(transport);
    private final ScoreApiClient scores = new ScoreApiClient(transport);

    private String authorization;
    private String username;
    private long sessionVersion;

    public String getUsername() {
        return username;
    }

    public void register(String username, String password, ApiCallback<String> callback) {
        auth.register(username, password, forSession(sessionVersion, callback));
    }

    public void login(String username, String password, ApiCallback<String> callback) {
        logout();
        String candidate = AuthApiClient.basicAuthorization(username, password);
        auth.login(candidate, forSession(sessionVersion, new ApiCallback<>() {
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
        }));
    }

    public void logout() {
        sessionVersion++;
        authorization = null;
        username = null;
    }

    public void saveScore(int score, UUID requestId, ApiCallback<Integer> callback) {
        if (requireLogin(callback)) {
            scores.saveScore(authorization, score, requestId, forSession(sessionVersion, callback));
        }
    }

    public void getLatestScore(ApiCallback<OptionalInt> callback) {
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
