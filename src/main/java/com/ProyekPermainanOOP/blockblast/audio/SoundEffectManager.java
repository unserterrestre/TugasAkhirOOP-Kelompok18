package com.ProyekPermainanOOP.blockblast.audio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.ObjectMap;

public class SoundEffectManager implements Disposable {
    private static final SoundEffectManager INSTANCE = new SoundEffectManager();
    private final ObjectMap<String, Sound> sounds = new ObjectMap<>();
    private boolean enabled = true;

    private SoundEffectManager() {
    }

    public static SoundEffectManager getInstance() {
        return INSTANCE;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void playPlaceSound() {
        play("place");
    }

    public void playClearSound(int comboLevel) {
        play("clear-" + Math.min(8, Math.max(0, comboLevel - 1)));
    }

    public void playPowerUpSound() {
        play("power");
    }

    public void playLifeLostSound() {
        play("life-lost");
    }

    public void playUndoSound() {
        play("undo");
    }

    private void play(String name) {
        if (!enabled) {
            return;
        }
        try {
            if (!sounds.containsKey(name)) {
                sounds.put(name, Gdx.audio.newSound(Gdx.files.internal("audio/" + name + ".wav")));
            }
            sounds.get(name).play();
        } catch (RuntimeException failure) {
            Gdx.app.log("Audio", "Efek suara tidak tersedia: " + name);
        }
    }

    @Override
    public void dispose() {
        for (Sound sound : sounds.values()) {
            sound.dispose();
        }
        sounds.clear();
        enabled = true;
    }
}
