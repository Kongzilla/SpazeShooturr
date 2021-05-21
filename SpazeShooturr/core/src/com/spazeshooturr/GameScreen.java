package com.spazeshooturr;

import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

public class GameScreen implements Screen {

    // screen

    private Camera camera;
    private Viewport viewport;

    // graphics
    private SpriteBatch batch;
    private TextureAtlas textureAtlas;

    private TextureRegion[] backgrounds;
    private TextureRegion backgroundFilter, backgroundFilterLight;
    private float backgroundHeight; // height of background in World Units

    private TextureRegion playerShipTextureRegion, enemyShipTextureRegion,
            playerShieldTextureRegion, enemyShieldTextureRegion;

    // timing
    private float[] backgroundOffsets = {0, 0, 0, 0, 0};
    private float backgroundMaxScrollingSpeed;

    // world parameters
    private final int WORLD_WIDTH = 72;
    private final int WORLD_HEIGHT = 128;

    // game objects
    private SpaceShip playerSpaceShip;
    private SpaceShip enemySpaceShip;
    GameScreen() {

        camera = new OrthographicCamera();
        viewport = new StretchViewport(WORLD_WIDTH, WORLD_HEIGHT, camera);

        initTextures();
        initGameObjects();

        batch = new SpriteBatch();
    }

    private void initTextures() {
        // set up the texture atlas
        textureAtlas = new TextureAtlas("./spritesAtlas/spazeShooturrSprites.atlas");

        backgrounds = new TextureRegion[5];
        backgrounds[0] = textureAtlas.findRegion("StarBackground00");
        backgrounds[1] = textureAtlas.findRegion("StarBackground01");
        backgrounds[2] = textureAtlas.findRegion("StarBackground02");
        backgrounds[3] = textureAtlas.findRegion("StarBackground03");
        backgrounds[4] = textureAtlas.findRegion("StarBackground04");
        backgroundFilter = textureAtlas.findRegion("DarkBackgroundFilter");
        backgroundFilterLight = textureAtlas.findRegion("DarkBackgroundFilterLight");

        backgroundHeight = WORLD_HEIGHT * 2;
        backgroundMaxScrollingSpeed = (float)WORLD_HEIGHT / 2;

        // spaceship textures
        playerShipTextureRegion = textureAtlas.findRegion("SpaceShip");
        enemyShipTextureRegion = textureAtlas.findRegion("EnemySpaceShip");
        enemyShipTextureRegion.flip(false, true);

        playerShieldTextureRegion = textureAtlas.findRegion("ShieldBlue");
        enemyShieldTextureRegion = textureAtlas.findRegion("ShieldEnemyRed");
    }

    private void initGameObjects() {
        playerSpaceShip = new SpaceShip(WORLD_WIDTH / 2, WORLD_HEIGHT / 4,7, 7, 2, 3,
                playerShipTextureRegion, playerShieldTextureRegion);
        enemySpaceShip = new SpaceShip(WORLD_WIDTH / 2, WORLD_HEIGHT * 3 / 4,7, 7, 2, 3,
                enemyShipTextureRegion, enemyShieldTextureRegion);
    }

    @Override
    public void show() {

    }

    @Override
    public void render(float deltaTime) {
        batch.begin();

        // scrolling background
        renderBackground(deltaTime);

        // enemy ships
        enemySpaceShip.draw(batch);

        // player ships
        playerSpaceShip.draw(batch);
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
