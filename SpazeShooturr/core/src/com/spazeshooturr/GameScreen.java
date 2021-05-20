package com.spazeshooturr;

import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

public class GameScreen implements Screen {

    // screen

    private Camera camera;
    private Viewport viewport;

    // graphics
    private SpriteBatch batch;
//    private Texture background;
    private Texture[] backgrounds;
    private Texture backgroundFilter;
    private Texture backgroundFilterLight;

    // timing
//    private int backgroundOffset;
    private float[] backgroundOffsets = {0, 0, 0, 0, 0};
    private float backgroundMaxScrollingSpeed;

    // world parameters
    private final int WORLD_WIDTH = 64;
    private final int WORLD_HEIGHT = 128;

    GameScreen() {

        camera = new OrthographicCamera();
        viewport = new StretchViewport(WORLD_WIDTH, WORLD_HEIGHT, camera);

//        background = new Texture("StarBackground00.png");
//        backgroundOffset = 0;

        backgrounds = new Texture[5];
        backgrounds[0] = new Texture("StarBackground00.png");
        backgrounds[1] = new Texture("StarBackground01.png");
        backgrounds[2] = new Texture("StarBackground02.png");
        backgrounds[3] = new Texture("StarBackground03.png");
        backgrounds[4] = new Texture("StarBackground04.png");
        backgroundFilter = new Texture("DarkBackgroundFilter.png");
        backgroundFilterLight = new Texture("DarkBackgroundFilterLight.png");

        backgroundMaxScrollingSpeed = (float)WORLD_HEIGHT / 2;

        batch = new SpriteBatch();
    }

    @Override
    public void show() {

    }

    @Override
    public void render(float deltaTime) {
        batch.begin();

        // scrolling background
//        if (backgroundOffset % WORLD_HEIGHT == 0) {
//            backgroundOffset = 0;
//        }
//        backgroundOffset++;
//
//        batch.draw(background, 0, -backgroundOffset, WORLD_WIDTH, WORLD_HEIGHT);
//        batch.draw(background, 0, -backgroundOffset + WORLD_HEIGHT, WORLD_WIDTH, WORLD_HEIGHT);
        renderBackground(deltaTime);

//        batch.draw(background, 0, 0, WORLD_WIDTH, WORLD_HEIGHT);
        batch.end();
    }

    private void renderBackground(float deltaTime) {
        backgroundOffsets[0] += deltaTime * backgroundMaxScrollingSpeed / 15;
        backgroundOffsets[1] += deltaTime * backgroundMaxScrollingSpeed / 12;
        backgroundOffsets[2] += deltaTime * backgroundMaxScrollingSpeed / 9;
        backgroundOffsets[3] += deltaTime * backgroundMaxScrollingSpeed / 3;
        backgroundOffsets[4] += deltaTime * backgroundMaxScrollingSpeed;

        for (int layer = 0; layer < backgroundOffsets.length; layer++) {
            if (backgroundOffsets[layer] > WORLD_HEIGHT) {
                backgroundOffsets[layer] = 0;
            }
            batch.draw(backgrounds[layer], 0, -backgroundOffsets[layer], WORLD_WIDTH, WORLD_HEIGHT);
            batch.draw(backgrounds[layer], 0, -backgroundOffsets[layer] + WORLD_HEIGHT, WORLD_WIDTH, WORLD_HEIGHT);
            if (layer == 2) {
                batch.draw(backgroundFilterLight, 0, 0, WORLD_WIDTH, WORLD_HEIGHT);
            }
            else if (layer == 4) {
                batch.draw(backgroundFilter, 0, 0, WORLD_WIDTH, WORLD_HEIGHT);
            }
        }
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
        batch.setProjectionMatrix(camera.combined);
    }

    @Override
    public void pause() {

    }

    @Override
    public void resume() {

    }

    @Override
    public void hide() {

    }

    @Override
    public void dispose() {

    }
}
