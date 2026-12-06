package com.ProyekPermainanOOP.blockblast.graphics;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;

public final class VectorFontFactory {
    public static final float HUD_BASE_SCALE = 0.50f;
    public static final float BIG_BASE_SCALE = 0.34f;

    private VectorFontFactory() {
    }

    public static BitmapFont createHudFont() {
        return load("hud", HUD_BASE_SCALE);
    }

    public static BitmapFont createBigFont() {
        return load("title", BIG_BASE_SCALE);
    }

    private static BitmapFont load(String name, float scale) {
        BitmapFont font = new BitmapFont(Gdx.files.internal("fonts/" + name + ".fnt"));
        font.getRegion().getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        font.setUseIntegerPositions(false);
        font.getData().setScale(scale);
        return font;
    }
}
