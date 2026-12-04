package com.ProyekPermainanOOP.blockblast.backend;

import com.badlogic.gdx.utils.JsonWriter;

import java.net.http.HttpRequest;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

final class AuthApiClient {
    private final ApiTransport api;

    AuthApiClient(ApiTransport api) {
        this.api = api;
    }

    void register(String username, String password, ApiCallback<String> callback) {
        var json = JsonWriter.OutputType.json;
        String body = "{\"username\":" + json.quoteValue(username)
                + ",\"password\":" + json.quoteValue(password) + "}";
        api.send(api.request("/api/auth/register", null)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body)).build(),
                response -> response.getString("username"), callback);
    }

    void login(String authorization, ApiCallback<String> callback) {
        api.send(api.request("/api/auth/me", authorization).GET().build(),
                response -> response.getString("username"), callback);
    }

    static String basicAuthorization(String username, String password) {
        return "Basic " + Base64.getEncoder().encodeToString(
                (username + ":" + password).getBytes(StandardCharsets.UTF_8));
    }
}
