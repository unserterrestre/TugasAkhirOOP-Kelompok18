package com.ProyekPermainanOOP.blockblast.backend;

import java.util.OptionalInt;

final class ScoreApiClient {
    private final ApiTransport api;

    ScoreApiClient(ApiTransport api) {
        this.api = api;
    }

    void saveScore(String authorization, int score, String requestId, ApiCallback<Integer> callback) {
        api.send("/api/scores", authorization, "{\"score\":" + score + "}", requestId,
                response -> response.getInt("score"), callback);
    }

    void getLatestScore(String authorization, ApiCallback<OptionalInt> callback) {
        api.send("/api/scores/mine/latest", authorization, null, null,
                response -> response == null ? OptionalInt.empty() : OptionalInt.of(response.getInt("score")),
                callback);
    }
}
