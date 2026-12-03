package com.ProyekPermainanOOP.blockblast.backend;

import java.net.http.HttpRequest;
import java.util.OptionalInt;
import java.util.UUID;

final class ScoreApiClient {
    private final ApiTransport api;

    ScoreApiClient(ApiTransport api) {
        this.api = api;
    }

    void saveScore(String authorization, int score, UUID requestId, ApiCallback<Integer> callback) {
        api.send(api.request("/api/scores", authorization)
                .header("Content-Type", "application/json")
                .header("Idempotency-Key", requestId.toString())
                .POST(HttpRequest.BodyPublishers.ofString("{\"score\":" + score + "}")).build(),
                response -> response.getInt("score"), callback);
    }

    void getLatestScore(String authorization, ApiCallback<OptionalInt> callback) {
        api.send(api.request("/api/scores/mine/latest", authorization).GET().build(),
                response -> response == null ? OptionalInt.empty() : OptionalInt.of(response.getInt("score")),
                callback);
    }
}
