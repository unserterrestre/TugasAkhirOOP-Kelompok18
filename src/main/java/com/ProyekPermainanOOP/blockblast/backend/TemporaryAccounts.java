package com.ProyekPermainanOOP.blockblast.backend;

import com.badlogic.gdx.Gdx;

// Only the browser build calls this adapter when no API origin is configured.
final class TemporaryAccounts {
    private TemporaryAccounts() {
    }

    static native void authenticate(String username, String password, boolean register, ApiCallback<String> callback) /*-{
        function complete(name, error) {
            @com.ProyekPermainanOOP.blockblast.backend.TemporaryAccounts::deliver(Lcom/ProyekPermainanOOP/blockblast/backend/ApiCallback;Ljava/lang/String;Ljava/lang/String;)(callback, name, error);
        }

        var name = username.toLowerCase();
        var storageKey = 'pusaka:account:v1:' + name;
        try {
            var storage = $wnd.sessionStorage;
            var raw = storage.getItem(storageKey);
            if (register && raw !== null) {
                complete(null, 'Username sudah terdaftar.');
                return;
            }
            if (!register && raw === null) {
                complete(null, 'Username atau password salah.');
                return;
            }

            var account = register ? null : $wnd.JSON.parse(raw);
            var salt = register ? $wnd.crypto.getRandomValues(new $wnd.Uint8Array(16)) : decode(account.salt);
            var encoder = new $wnd.TextEncoder();
            var crypto = $wnd.crypto.subtle;
            crypto.importKey('raw', encoder.encode(password), 'PBKDF2', false, ['deriveBits'])
                .then(function (key) {
                    return crypto.deriveBits({name: 'PBKDF2', hash: 'SHA-256', salt: salt, iterations: 600000}, key, 256);
                })
                .then(function (bits) {
                    var hash = encode(new $wnd.Uint8Array(bits));
                    if (register) {
                        if (storage.getItem(storageKey) !== null) {
                            complete(null, 'Username sudah terdaftar.');
                            return;
                        }
                        storage.setItem(storageKey, $wnd.JSON.stringify({salt: encode(salt), hash: hash}));
                    } else if (account.hash !== hash) {
                        complete(null, 'Username atau password salah.');
                        return;
                    }
                    complete(name, null);
                })['catch'](function () {
                    complete(null, 'Penyimpanan sementara browser tidak tersedia.');
                });
        } catch (error) {
            complete(null, 'Penyimpanan sementara browser tidak tersedia.');
        }

        function encode(bytes) {
            return $wnd.btoa($wnd.String.fromCharCode.apply(null, bytes));
        }

        function decode(encoded) {
            var value = $wnd.atob(encoded);
            var bytes = new $wnd.Uint8Array(value.length);
            for (var i = 0; i < value.length; i++) {
                bytes[i] = value.charCodeAt(i);
            }
            return bytes;
        }
    }-*/;

    private static void deliver(ApiCallback<String> callback, String username, String error) {
        Gdx.app.postRunnable(() -> {
            if (error == null) {
                callback.onSuccess(username);
            } else {
                callback.onFailure(error);
            }
        });
    }

    static native void saveScore(String username, int score) /*-{
        $wnd.sessionStorage.setItem('pusaka:score:v1:' + username, String(score));
    }-*/;

    static native int getLatestScore(String username) /*-{
        var score = $wnd.sessionStorage.getItem('pusaka:score:v1:' + username);
        return score === null ? -1 : Number(score);
    }-*/;
}
