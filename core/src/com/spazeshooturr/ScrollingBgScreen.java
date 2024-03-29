package com.spazeshooturr;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

/**
 *  Abstract Class implementing <b>gdx.Screen</b>
 *  and draws a scrolling star background upon rendering.
 *  Allows child class to add additional elements to draw
 *  and to manipulate background animation.
 */
public abstract class ScrollingBgScreen implements Screen {

    // screen
    protected Camera camera;
    protected Viewport viewport;
    protected Stage stage;

    // graphics
    protected SpriteBatch batch;
    protected TextureAtlas textureAtlas;

    protected TextureRegion[] backgrounds;
    protected TextureRegion backgroundFilter, backgroundFilterLight;
    protected float backgroundHeight; // height of background in World Units

    // timing
    protected float[] backgroundOffsets;
    protected float backgroundMaxScrollingSpeed;

    // world parameters
    protected final float WORLD_HEIGHT = 128;
    protected final float WORLD_WIDTH = Gdx.graphics.getWidth() * WORLD_HEIGHT / Gdx.graphics.getHeight();
    protected int backgroundMode = 0;
    private int nbBackgroundLayers = 0;

    // speed transition
    // TODO : refactor in a cleaner way
    protected boolean isChangingSpeed = false;
    protected boolean isHalfTransition = false;
    protected float transitionDeltaTime = 0f;
    protected float halfTime = 0f;
    protected float initialSpeed = 0f;
    protected float targetSpeed = 0f;
    protected final float fastCruiseSpeed = WORLD_HEIGHT * 8;
    protected float speedDifference = 0f;
    protected float elapsedDeltaTime = 0f;
    protected float totalElapsedDeltaTime = 0f;

    // level change
    protected boolean queueChangeLevel = false;
    protected boolean changeLevelNow = false;

    // util objects
    ScreenNavigation screenNavigation;

    /**
     *  Initializes <b>OrthographicCamera</b>, <b>StretchViewport</b>,
     *  <b>SpriteBatch</b>, textures and game objects.
     *  Can render background in different modes
     *  @param textureAtlas type <b>TextureAtlas</b> :
     *                      texture atlas to provide for all textures
     *  @param screenNavigation type <b>ScreenNavigation</b> : ScreenNavigation object
     *                          to allow child class to navigate between screens
     *  @param backgroundMode type <b>int</b> :
     *                        0 = slow scroll for menu
     *                        1 = fast scroll for game session
     *  @param backgroundOffsets type <b>float[]</b> : backgroundOffsets of previous ScrollingBgScreen
     *                           to allow seamless transition. Will be initialized if length == 0.
     */
    ScrollingBgScreen(TextureAtlas textureAtlas, ScreenNavigation screenNavigation, int backgroundMode, float[] backgroundOffsets) {
        this.backgroundMode = backgroundMode;
        this.screenNavigation = screenNavigation;

        camera = new OrthographicCamera();
        viewport = new StretchViewport(WORLD_WIDTH, WORLD_HEIGHT, camera);
        stage = new Stage(viewport);
        Gdx.input.setInputProcessor(stage);

        initTextures(textureAtlas, backgroundOffsets);
        initObjectContents();

        batch = new SpriteBatch();
    }

    // abstract methods

    /**
     *  Called inside <b>constructor</b>, child class must implement
     *  and add any additional objects to initialize inside this method.
     */
    protected abstract void initObjectContents();

    /**
     *  Called inside <b>constructor</b>, child class must implement
     *  and add any additional textures to initialize inside this method.
     *  Method is called after background and other textures initialization
     *  needed by <b>ScrollingBgScreen</b>
     */
    protected abstract void initAdditionalTextures();

    /**
     *  Called inside <b>render</b>, child class must implement
     *  and add any content to render inside this method.
     *  Method is called after background and other textures rendering
     *  made by <b>ScrollingBgScreen.render</b>
     */
    protected abstract void renderContent(float deltaTime);

    /**
     *  Called inside <b>hide</b>, child class must implement
     *  and add any objects to clear or reset inside this method.
     */
    protected abstract void clearAndReset();

    /**
     *  Implement music to be played for this screen.
     */
    protected abstract void playMusic();

    /**
     *  Implement music to stop for this screen.
     */
    protected abstract void stopMusic();

    /**
     *  Implement screen to change to after <b>speedTransitionAndLevelChange</b> call
     *  if <b>this.shouldChangeLevel</b> is set to <b>true</b>.
     */
    protected abstract void defaultChangeScreen();

    // overrides

    @Override
    public void show() {
        playMusic();
        initObjectContents();
    }

    @Override
    public void render(float deltaTime) {
        batch.begin();

        // scrolling background
        checkAndChangeSpeed(deltaTime);
        renderBackground(deltaTime);
        renderContent(deltaTime);
        checkChangeLevel();

        batch.end();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
        batch.setProjectionMatrix(camera.combined);
    }

    @Override
    public void pause() {
        stopMusic();
    }

    @Override
    public void resume() {
        playMusic();
    }

    @Override
    public void hide() {
        stopMusic();
        clearAndReset();
    }

    @Override
    public void dispose() {
        stopMusic();
    }

    // public methods

    public void setBackgroundOffsets(float[] backgroundOffsets) {
        this.backgroundOffsets = backgroundOffsets;
    }

    // protected methods

    protected float[] getBackgroundOffsets() {
        return backgroundOffsets.clone();
    }

    /**
     * Launches change in background scrolling speed with a transition, and allows for screen change after transition
     * @param transitionTimeInSec type <b>float</b> : transition time in seconds
     *                            for the background scrolling speed
     * @param targetSpeed type <b>float</b> : background scrolling speed to transition to
     * @param changeLevel type <b>boolean</b> : set to true to change screen
     *                    at the end of speed transition
     */
    protected void speedTransitionAndLevelChange(float transitionTimeInSec, float targetSpeed, boolean changeLevel) {
        this.targetSpeed = targetSpeed;
        initialSpeed = backgroundMaxScrollingSpeed;
        transitionDeltaTime = transitionTimeInSec;
        elapsedDeltaTime = 0f;
        totalElapsedDeltaTime = 0f;
        isChangingSpeed = true;
        isHalfTransition = false;
        speedDifference = fastCruiseSpeed - initialSpeed;

        this.queueChangeLevel = changeLevel;
    }

    // private methods

    private void initTextures(TextureAtlas textureAtlas, float[] backgroundOffsets) {
        this.textureAtlas = textureAtlas;
        switch (backgroundMode) {
            case 1:
                nbBackgroundLayers = 5;
                break;
            default :
                nbBackgroundLayers = 4;
        }

        if (backgroundOffsets.length > 0) {
            this.backgroundOffsets = backgroundOffsets;
        }
        else {
            backgrounds = new TextureRegion[5];
            this.backgroundOffsets = new float[]{0, 0, 0, 0, 0};
        }

        backgrounds[0] = textureAtlas.findRegion(ConstStrings.Texture.StarBg0);
        backgrounds[1] = textureAtlas.findRegion(ConstStrings.Texture.StarBg1);
        backgrounds[2] = textureAtlas.findRegion(ConstStrings.Texture.StarBg2);
        backgrounds[3] = textureAtlas.findRegion(ConstStrings.Texture.StarBg3);
        backgrounds[4] = textureAtlas.findRegion(ConstStrings.Texture.StarBg4);
        backgroundFilter = textureAtlas.findRegion(ConstStrings.Texture.FilterBg);
        backgroundFilterLight = textureAtlas.findRegion(ConstStrings.Texture.FilterBgLight);

        backgroundHeight = WORLD_HEIGHT * 2;
        if (backgroundMode == 1) {
            backgroundMaxScrollingSpeed = WORLD_HEIGHT / 2;
        }
        else {
            backgroundMaxScrollingSpeed = WORLD_HEIGHT / 8;
        }

        initAdditionalTextures();
    }

    private void renderBackground(float deltaTime) {
        backgroundOffsets[0] += deltaTime * backgroundMaxScrollingSpeed / 15;
        backgroundOffsets[1] += deltaTime * backgroundMaxScrollingSpeed / 12;
        backgroundOffsets[2] += deltaTime * backgroundMaxScrollingSpeed / 9;
        backgroundOffsets[3] += deltaTime * backgroundMaxScrollingSpeed / 3;
        backgroundOffsets[4] += deltaTime * backgroundMaxScrollingSpeed;

        for (int layer = 0; layer < nbBackgroundLayers; layer++) {
            if (backgroundOffsets[layer] > WORLD_HEIGHT) {
                backgroundOffsets[layer] = 0;
            }
            batch.draw(backgrounds[layer], 0, -backgroundOffsets[layer], WORLD_WIDTH, WORLD_HEIGHT);
            batch.draw(backgrounds[layer], 0, -backgroundOffsets[layer] + WORLD_HEIGHT, WORLD_WIDTH, WORLD_HEIGHT);
            if (layer == 0) {
                batch.draw(backgroundFilterLight, 0, 0, WORLD_WIDTH, WORLD_HEIGHT);
            }
            else if (layer == 4 && backgroundMode == 1) {
                batch.draw(backgroundFilterLight, 0, 0, WORLD_WIDTH, WORLD_HEIGHT);
            }
        }
    }


    private void checkAndChangeSpeed(float deltaTime) {
        if (isChangingSpeed) {
            halfTime = transitionDeltaTime / 2;
            if (totalElapsedDeltaTime < transitionDeltaTime) {
                float deltaPosition = elapsedDeltaTime / deltaTime;
                float totalDeltaPos = halfTime / deltaTime;
                float speedIncrement = speedDifference / totalDeltaPos;
                if (!isHalfTransition) {
                    if (backgroundMaxScrollingSpeed >= fastCruiseSpeed) {
                        isHalfTransition = true;
                        initialSpeed = backgroundMaxScrollingSpeed;
                        elapsedDeltaTime = 0f;
                        speedDifference = targetSpeed - initialSpeed;
                    }
                }
                backgroundMaxScrollingSpeed = initialSpeed + (deltaPosition * speedIncrement);
                elapsedDeltaTime += deltaTime;
                totalElapsedDeltaTime += deltaTime;
            }
            else {
                isChangingSpeed = false;
                queueChangeLevel = false;
                changeLevelNow = true;
            }
        }
    }

    private void checkChangeLevel() {
        if (changeLevelNow == true) {
            changeLevelNow = false;
            defaultChangeScreen();
        }
    }
}
