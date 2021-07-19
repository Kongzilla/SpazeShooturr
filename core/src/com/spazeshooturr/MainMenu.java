package com.spazeshooturr;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import java.util.LinkedList;
import java.util.ListIterator;

public class MainMenu extends ScrollingBgScreen {

    MainMenu(TextureAtlas textureAtlas, ScreenNavigation screenNavigation,  float[] backgroundOffsets) {
        super(textureAtlas, screenNavigation, 0, backgroundOffsets);
    }

    @Override
    protected void initObjectContents() {

    }

    @Override
    protected void initAdditionalTextures() {

    }

    @Override
    protected void renderContent(float deltaTime) {

    }

    @Override
    protected void playMusic() {
        SoundPlayer.mainTheme(true);
    }

    @Override
    protected void stopMusic() {
        SoundPlayer.mainTheme(false);
    }

    @Override
    public void dispose() {
    }
}
