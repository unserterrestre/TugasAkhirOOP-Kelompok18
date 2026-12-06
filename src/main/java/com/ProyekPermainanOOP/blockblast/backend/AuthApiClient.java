package com.ProyekPermainanOOP.blockblast.backend;

import com.badlogic.gdx.utils.Base64Coder;
import com.badlogic.gdx.utils.JsonWriter;

import java.nio.charset.StandardCharsets;

final class AuthApiClient {
    private final ApiTransport api;

    AuthApiClient(ApiTransport api) {
        this.api = api;
    }

    void register(String username, String password, ApiCallback<String> callback) {
        var json = JsonWriter.OutputType.json;
        String body = "{\"username\":" + json.quoteValue(username)
                + ",\"password\":" + json.quoteValue(password) + "}";
        api.send("/api/auth/register", null, body, null,
                response -> response.getString("username"), callback);
    }

    void login(String authorization, ApiCallback<String> callback) {
        api.send("/api/auth/me", authorization, null, null,
                response -> response.getString("username"), callback);
    }

    static String basicAuthorization(String username, String password) {
        return "Basic " + new String(Base64Coder.encode(
                (username + ":" + password).getBytes(StandardCharsets.UTF_8)));
    }
}
