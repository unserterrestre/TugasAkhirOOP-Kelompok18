package com.ProyekPermainanOOP.blockblast.backend;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Net;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;

import java.util.function.Function;

final class ApiTransport {
    private static final String UNAVAILABLE = "Server tidak tersedia. Coba lagi.";
    private final String base;

    ApiTransport(String base) {
        this.base = base;
    }

    <T> void send(String path, String authorization, String body, String requestId,
                  Function<JsonValue, T> decode, ApiCallback<T> callback) {
        if (base.isEmpty()) {
            Gdx.app.postRunnable(() -> callback.onFailure("Server akun belum dikonfigurasi."));
            return;
        }

        Net.HttpRequest request = new Net.HttpRequest(body == null ? Net.HttpMethods.GET : Net.HttpMethods.POST);
        request.setUrl(base + path);
        request.setTimeOut(8000);
        if (Gdx.app.getType() != com.badlogic.gdx.Application.ApplicationType.WebGL) {
            request.setFollowRedirects(false);
        }
        request.setHeader("Accept", "application/json");
        if (authorization != null) {
            request.setHeader("Authorization", authorization);
        }
        if (body != null) {
            request.setHeader("Content-Type", "application/json; charset=UTF-8");
            request.setContent(body);
        }
        if (requestId != null) {
            request.setHeader("Idempotency-Key", requestId);
        }

        Gdx.net.sendHttpRequest(request, new Net.HttpResponseListener() {
            @Override
            public void handleHttpResponse(Net.HttpResponse response) {
                int status = response.getStatus().getStatusCode();
                String responseBody = status >= 200 && status < 300 && status != 204
                        ? response.getResultAsString() : null;
                Gdx.app.postRunnable(() -> {
                    if (status < 200 || status >= 300) {
                        callback.onFailure(errorMessage(status, path));
                        return;
                    }
                    T result;
                    try {
                        result = decode.apply(responseBody == null ? null : new JsonReader().parse(responseBody));
                    } catch (RuntimeException invalidResponse) {
                        callback.onFailure("Respons server tidak dapat dibaca.");
                        return;
                    }
                    callback.onSuccess(result);
                });
            }

            @Override
            public void failed(Throwable failure) {
                Gdx.app.postRunnable(() -> callback.onFailure(UNAVAILABLE));
            }

            @Override
            public void cancelled() {
                Gdx.app.postRunnable(() -> callback.onFailure("Permintaan dibatalkan."));
            }
        });
    }

    private static String errorMessage(int status, String path) {
        switch (status) {
            case 400: return "Data yang dikirim tidak valid.";
            case 401: return path.equals("/api/auth/me")
                    ? "Username atau password salah." : "Sesi akun ditolak. Silakan login kembali.";
            case 409: return path.equals("/api/auth/register")
                    ? "Username sudah terdaftar." : "Penyimpanan skor mengalami konflik.";
            default: return  status >= 500 ? UNAVAILABLE : "Permintaan gagal (HTTP " + status + ").";
        }
    }
}
