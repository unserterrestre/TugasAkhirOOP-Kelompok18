package com.ProyekPermainanOOP.blockblast.backend;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.function.Function;

final class ApiTransport {
    private final URI base;
    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(4)).build();

    ApiTransport() {
        base = URI.create(System.getProperty("pusaka.api.url", "http://127.0.0.1:8080"));
        String host = base.getHost();
        boolean loopback = "localhost".equalsIgnoreCase(host) || "127.0.0.1".equals(host)
                || "[::1]".equals(host);
        if (host == null || base.getUserInfo() != null || !("https".equalsIgnoreCase(base.getScheme())
                || (loopback && "http".equalsIgnoreCase(base.getScheme())))) {
            throw new IllegalArgumentException("Gunakan HTTPS untuk server di luar localhost.");
        }
    }

    HttpRequest.Builder request(String path, String authorization) {
        HttpRequest.Builder request = HttpRequest.newBuilder(base.resolve(path))
                .timeout(Duration.ofSeconds(8)).header("Accept", "application/json");
        if (authorization != null) {
            request.header("Authorization", authorization);
        }
        return request;
    }

    <T> void send(HttpRequest request, Function<JsonValue, T> decode, ApiCallback<T> callback) {
        var app = Gdx.app;
        client.sendAsync(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8))
                .whenComplete((response, failure) -> app.postRunnable(() -> {
                    if (failure != null) {
                        callback.onFailure("Server tidak tersedia. Coba lagi.");
                        return;
                    }
                    int status = response.statusCode();
                    if (status < 200 || status >= 300) {
                        callback.onFailure(errorMessage(status, request.uri().getPath()));
                        return;
                    }

                    T result;
                    try {
                        result = decode.apply(status == 204 ? null : new JsonReader().parse(response.body()));
                    } catch (RuntimeException invalidResponse) {
                        callback.onFailure("Respons server tidak dapat dibaca.");
                        return;
                    }
                    callback.onSuccess(result);
                }));
    }

    private static String errorMessage(int status, String path) {
        return switch (status) {
            case 400 -> "Data yang dikirim tidak valid.";
            case 401 -> path.equals("/api/auth/me")
                    ? "Username atau password salah." : "Sesi akun ditolak. Silakan login kembali.";
            case 409 -> path.equals("/api/auth/register")
                    ? "Username sudah terdaftar." : "Penyimpanan skor mengalami konflik.";
            default -> status >= 500 ? "Server tidak tersedia. Coba lagi."
                    : "Permintaan gagal (HTTP " + status + ").";
        };
    }
}
