package com.ProyekPermainanOOP.blockblast.web;

import com.ProyekPermainanOOP.blockblast.Main;
import com.badlogic.gdx.ApplicationListener;
import com.badlogic.gdx.backends.gwt.GwtApplication;
import com.badlogic.gdx.backends.gwt.GwtApplicationConfiguration;

public final class GwtLauncher extends GwtApplication {
    @Override
    public GwtApplicationConfiguration getConfig() {
        GwtApplicationConfiguration config = new GwtApplicationConfiguration();
        config.padHorizontal = 0;
        config.padVertical = 0;
        config.antialiasing = true;
        config.useAccelerometer = false;
        return config;
    }

    @Override
    public ApplicationListener createApplicationListener() {
        String origin = apiOrigin();
        if (!origin.isEmpty()) {
            warmUpBackend(origin);
        }
        return new Main(origin, GwtLauncher::newScoreKey);
    }

    private static native void warmUpBackend(String origin) /*-{
        $wnd.fetch(origin + '/api/health', {
            credentials: 'omit',
            cache: 'no-store',
            redirect: 'error'
        })['catch'](function () {
            // Account requests report connectivity problems when the player uses them.
        });
    }-*/;

    private static native String newScoreKey() /*-{
        var bytes = new Uint8Array(16);
        $wnd.crypto.getRandomValues(bytes);
        bytes[6] = (bytes[6] & 15) | 64;
        bytes[8] = (bytes[8] & 63) | 128;
        var key = '';
        for (var i = 0; i < bytes.length; i++) {
            if (i === 4 || i === 6 || i === 8 || i === 10) key += '-';
            key += ('0' + bytes[i].toString(16)).slice(-2);
        }
        return key;
    }-*/;

    private static native String apiOrigin() /*-{
        var configured = $wnd.PUSAKA_API_URL;
        if (typeof configured !== 'string' || !configured.trim()) return '';
        try {
            var url = new $wnd.URL(configured);
            return url.protocol === 'https:' && !url.username && !url.password
                && url.pathname === '/' && !url.search && !url.hash ? url.origin : '';
        } catch (e) {
            return '';
        }
    }-*/;
}
