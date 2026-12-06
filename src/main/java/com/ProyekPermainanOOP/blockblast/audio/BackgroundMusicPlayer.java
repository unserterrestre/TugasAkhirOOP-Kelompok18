package com.ProyekPermainanOOP.blockblast.audio;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.utils.Disposable;

public class BackgroundMusicPlayer implements Disposable {
    private Music music;
    private boolean muted;
    private boolean started;

    public BackgroundMusicPlayer() {
        try {
            music = Gdx.audio.newMusic(Gdx.files.internal("audio/background.wav"));
            music.setLooping(true);
            if (Gdx.app.getType() != Application.ApplicationType.WebGL) {
                start();
            }
        } catch (RuntimeException failure) {
            Gdx.app.log("Audio", "Musik latar tidak tersedia.");
        }
    }

    public void start() {
        if (!started && music != null) {
            try {
                music.play();
                started = true;
            } catch (RuntimeException failure) {
                Gdx.app.log("Audio", "Pemutaran musik belum tersedia.");
            }
        }
    }

    public void toggleMute() {
        muted = !muted;
        if (music != null) {
            music.setVolume(muted ? 0f : 1f);
        }
    }

    public boolean isMuted() {
        return muted;
    }

    @Override
    public void dispose() {
        if (music != null) {
            music.dispose();
            music = null;
        }
    }
}
