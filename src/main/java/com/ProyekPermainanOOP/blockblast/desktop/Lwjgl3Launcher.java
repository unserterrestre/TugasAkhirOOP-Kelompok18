
package com.ProyekPermainanOOP.blockblast.desktop;

import com.ProyekPermainanOOP.blockblast.Main;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.graphics.glutils.HdpiMode;

public class Lwjgl3Launcher {

    public static void main(String[] args) {

        Lwjgl3ApplicationConfiguration config =
                new Lwjgl3ApplicationConfiguration();

        // Nama aplikasi
        config.setTitle("Pusaka - Ilmu Kuno Menjadi Keseruan");

        // Ikon aplikasi Mahjong
        config.setWindowIcon("icon128.png");

        // Ukuran jendela game
        config.setWindowedMode(576, 800);

        // Konfigurasi tampilan
        config.setBackBufferConfig(8, 8, 8, 8, 16, 0, 4);
        config.setHdpiMode(HdpiMode.Pixels);

        // Pengaturan FPS
        config.useVsync(true);
        config.setForegroundFPS(
                Lwjgl3ApplicationConfiguration
                        .getDisplayMode().refreshRate + 1
        );

        // Menjalankan game
        new Lwjgl3Application(new Main(), config);
    }
}
