package com.spazeshooturr;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import java.util.LinkedList;
import java.util.ListIterator;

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
            playerShieldTextureRegion, enemyShieldTextureRegion,
            basicLaserTextureRegion, enemyLaserTextureRegion;

    // timing
    private float[] backgroundOffsets = {0, 0, 0, 0, 0};
    private float backgroundMaxScrollingSpeed;

    // world parameters
    private final int WORLD_WIDTH = 72;
    private final int WORLD_HEIGHT = 128;
    private final float TOUCH_MOVEMENT_THRESHOLD = 0.5F;

    // game objects
    private PlayerSpaceShip playerSpaceShip;
    private EnemySpaceShip enemySpaceShip;
    private LinkedList<LaserBullet> playerLaserList;
    private LinkedList<LaserBullet> enemyLaserList;

    GameScreen() {

        camera = new OrthographicCamera();
        viewport = new StretchViewport(WORLD_WIDTH, WORLD_HEIGHT, camera);

        initTextures();
        initGameObjects();

        batch = new SpriteBatch();
    }

    private void initTextures() {
        // set up the texture atlas
        textureAtlas = new TextureAtlas("spritesAtlas/spazeShooturrSprites.atlas");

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

        basicLaserTextureRegion = textureAtlas.findRegion("BulletBlue");
        enemyLaserTextureRegion = textureAtlas.findRegion("BulletRed");
    }

    private void initGameObjects() {
        playerSpaceShip = new PlayerSpaceShip((float)WORLD_WIDTH / 2F, (float)WORLD_HEIGHT / 4F,7, 7, 70, 6,
                1F, 4, 75, 0.2F,
                playerShipTextureRegion, playerShieldTextureRegion, basicLaserTextureRegion);
        enemySpaceShip = new EnemySpaceShip(SpazeShooturr.random.nextFloat() * (WORLD_WIDTH - 10) + 5, (float)WORLD_HEIGHT * 3F / 4F,7, 7, 20, 2,
                1F, 4, 50, 1F,
                enemyShipTextureRegion, enemyShieldTextureRegion, enemyLaserTextureRegion);
        playerLaserList = new LinkedList<>();
        enemyLaserList = new LinkedList<>();
    }

    @Override
    public void show() {

    }

    @Override
    public void render(float deltaTime) {
        batch.begin();

        detectInput(deltaTime);

        moveEnemies(deltaTime);

        playerSpaceShip.update(deltaTime);
        enemySpaceShip.update(deltaTime);

        // scrolling background
        renderBackground(deltaTime);

        // enemy ships
        enemySpaceShip.draw(batch);

        // player ships
        playerSpaceShip.draw(batch);

        // lasers
        renderLasers(deltaTime);

        // collisions
        detectCollisions();

        batch.end();
    }

    private void detectInput(float deltaTime) {
        // keyboard input

        // max move distance

        // check keys

        float leftLimit, rightLimit, upLimit, downLimit;
        leftLimit = -playerSpaceShip.boundingBox.x;
        downLimit = -playerSpaceShip.boundingBox.y;
        rightLimit = WORLD_WIDTH - playerSpaceShip.boundingBox.x - playerSpaceShip.boundingBox.width;
        upLimit = (float)WORLD_HEIGHT - ((float)WORLD_HEIGHT / 3) - playerSpaceShip.boundingBox.y - playerSpaceShip.boundingBox.height;

        float movement = playerSpaceShip.movementSpeed * deltaTime;

        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT) && rightLimit > 0) {
            playerSpaceShip.translate(Math.min(movement, rightLimit), 0F);
        }
        if (Gdx.input.isKeyPressed(Input.Keys.UP) && upLimit > 0) {
            playerSpaceShip.translate(0F, Math.min(movement, upLimit));
        }
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT) && leftLimit < 0) {
            playerSpaceShip.translate(Math.max(-movement, leftLimit), 0F);
        }
        if (Gdx.input.isKeyPressed(Input.Keys.DOWN) && downLimit < 0) {
            playerSpaceShip.translate(0F, Math.max(-movement, downLimit));
        }

        // touch input (also mouse)
        if (Gdx.input.isTouched()) {
            // get screen position of touch
            float xTouchPixels = Gdx.input.getX();
            float yTouchPixels = Gdx.input.getY();

            // convert to world position
            Vector2 touchpoint = new Vector2(xTouchPixels, yTouchPixels);
            touchpoint = viewport.unproject(touchpoint);

            // calculate x and y differences
            Vector2 playerShipCenter = new Vector2(playerSpaceShip.drawingBox.x + playerSpaceShip.drawingBox.width / 2,
                    playerSpaceShip.drawingBox.y + playerSpaceShip.drawingBox.height / 2);

            float touchDistance = touchpoint.dst(playerShipCenter);
            if (touchDistance > TOUCH_MOVEMENT_THRESHOLD) {
                float xTouchDifference = touchpoint.x - playerShipCenter.x;
                float yTouchDifference = touchpoint.y - playerShipCenter.y;

                // scale to max speed of ship
                float xMove = xTouchDifference / touchDistance * playerSpaceShip.movementSpeed * deltaTime;
                float yMove = yTouchDifference / touchDistance * playerSpaceShip.movementSpeed * deltaTime;

                if (xMove > 0) xMove = Math.min(xMove, rightLimit);
                else xMove = Math.max(xMove, leftLimit);
                if (yMove > 0) yMove = Math.min(yMove, upLimit);
                else yMove = Math.max(yMove, downLimit);

                playerSpaceShip.translate(xMove, yMove);
            }
        }
    }

    private void moveEnemies(float deltaTime) {
        float leftLimit, rightLimit, upLimit, downLimit;
        leftLimit = -enemySpaceShip.boundingBox.x;
        downLimit = (float)WORLD_HEIGHT / 2 - enemySpaceShip.boundingBox.y;
        rightLimit = (float)WORLD_WIDTH - enemySpaceShip.boundingBox.x - enemySpaceShip.boundingBox.width;
        upLimit = (float)WORLD_HEIGHT - enemySpaceShip.boundingBox.y - enemySpaceShip.boundingBox.height;

        float movement = enemySpaceShip.movementSpeed * deltaTime;

        float xMove = enemySpaceShip.getDirectionVector().x * movement;
        float yMove = enemySpaceShip.getDirectionVector().y * movement;

        if (xMove > 0) xMove = Math.min(xMove, rightLimit);
        else xMove = Math.max(xMove, leftLimit);
        if (yMove > 0) yMove = Math.min(yMove, upLimit);
        else yMove = Math.max(yMove, downLimit);

        enemySpaceShip.translate(xMove, yMove);
    }

    private void detectCollisions() {
        // for each player laser, check collision on enemy
        ListIterator<LaserBullet> laserIterator = playerLaserList.listIterator();
        while(laserIterator.hasNext()) {
            LaserBullet laserBullet = laserIterator.next();
            if (enemySpaceShip.intersects(laserBullet.boundingBox)) {
                enemySpaceShip.hit(laserBullet);
                laserIterator.remove();
            }
        }

        // for each enemy laser, check collision on player
        laserIterator = enemyLaserList.listIterator();
        while(laserIterator.hasNext()) {
            LaserBullet laserBullet = laserIterator.next();
            if (playerSpaceShip.intersects(laserBullet.boundingBox)) {
                playerSpaceShip.hit(laserBullet);
                laserIterator.remove();
            }
        }

    }

    private void renderLasers(float deltaTime) {
        if (playerSpaceShip.canFireLaser()) {
            LaserBullet[] lasers = playerSpaceShip.fireLasers();
            for (LaserBullet laserBullet: lasers) {
                playerLaserList.add(laserBullet);
            }
        }
        if (enemySpaceShip.canFireLaser()) {
            LaserBullet[] lasers = enemySpaceShip.fireLasers();
            for (LaserBullet laserBullet: lasers) {
                enemyLaserList.add(laserBullet);
            }
        }

        ListIterator<LaserBullet> laserIterator = playerLaserList.listIterator();
        while(laserIterator.hasNext()) {
            LaserBullet laserBullet = laserIterator.next();
            laserBullet.draw(batch);
            laserBullet.boundingBox.y += laserBullet.movementSpeed * deltaTime;
            if (laserBullet.boundingBox.y > WORLD_HEIGHT) {
                laserIterator.remove();
            }
        }

        laserIterator = enemyLaserList.listIterator();
        while(laserIterator.hasNext()) {
            LaserBullet laserBullet = laserIterator.next();
            laserBullet.draw(batch);
            laserBullet.boundingBox.y -= laserBullet.movementSpeed * deltaTime;
            if (laserBullet.boundingBox.y + laserBullet.boundingBox.height < 0) {
                laserIterator.remove();
            }
        }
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
            if (layer == 0) {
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
