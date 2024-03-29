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
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.ui.ImageButton;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import java.util.LinkedList;
import java.util.ListIterator;

public class MainMenu extends ScrollingBgScreen {

    // buttons
    private ImageButton startImageButton, exitImageButton;
    private TextureRegion title;

    MainMenu(TextureAtlas textureAtlas, ScreenNavigation screenNavigation,  float[] backgroundOffsets) {
        super(textureAtlas, screenNavigation, 0, backgroundOffsets);
    }

    @Override
    protected void initObjectContents() {
        backgroundMaxScrollingSpeed = WORLD_HEIGHT / 8;
        startImageButton.addListener(new InputListener() {
            @Override
            public boolean touchDown (InputEvent event, float x, float y, int pointer, int button) {
                return true;
            }

            @Override
            public void touchUp (InputEvent event, float x, float y, int pointer, int button) {
                startGame();
            }
        });
        stage.addActor(startImageButton);

        exitImageButton.addListener(new InputListener() {
            @Override
            public boolean touchDown (InputEvent event, float x, float y, int pointer, int button) {
                return true;
            }

            @Override
            public void touchUp (InputEvent event, float x, float y, int pointer, int button) {
                screenNavigation.exit();
            }
        });
        stage.addActor(exitImageButton);

    }

    @Override
    protected void initAdditionalTextures() {
        title = textureAtlas.findRegion(ConstStrings.Texture.Title1);
        startImageButton = new ImageButton(new TextureRegionDrawable(textureAtlas.findRegion(ConstStrings.Texture.ButtonStart)));
        startImageButton.setSize(WORLD_WIDTH * 0.5f, WORLD_WIDTH * 0.5f * startImageButton.getHeight() / startImageButton.getWidth());
        startImageButton.setPosition(WORLD_WIDTH * 0.25f, WORLD_HEIGHT * 0.4f);
        exitImageButton = new ImageButton(new TextureRegionDrawable(textureAtlas.findRegion(ConstStrings.Texture.ButtonExit)));
        exitImageButton.setSize(WORLD_WIDTH * 0.5f, WORLD_WIDTH * 0.5f * exitImageButton.getHeight() / exitImageButton.getWidth());
        exitImageButton.setPosition(WORLD_WIDTH * 0.25f, WORLD_HEIGHT * 0.25f);
    }

    @Override
    protected void renderContent(float deltaTime) {
        batch.draw(title,0, WORLD_HEIGHT * 0.6f, WORLD_WIDTH, WORLD_WIDTH * title.getRegionHeight() / title.getRegionWidth());
        stage.act(deltaTime);
        startImageButton.draw(batch, 1f);
        exitImageButton.draw(batch, 1f);
    }

    @Override
    protected void clearAndReset() {
        stage.clear();
    }

    @Override
    protected void playMusic() {
        SoundPlayer.mainMenu(true);
    }

    @Override
    protected void stopMusic() {
        SoundPlayer.mainMenu(false);
    }

    @Override
    public void dispose() {
    }

    @Override
    protected void defaultChangeScreen() {
        screenNavigation.level1(backgroundOffsets);
    }

    private void startGame() {
        speedTransitionAndLevelChange(1.5f, WORLD_HEIGHT / 2, true);
    }
}
