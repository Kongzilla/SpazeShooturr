package com.spazeshooturr;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import java.util.LinkedList;
import java.util.ListIterator;
import java.util.Locale;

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
            basicLaserTextureRegion, enemyLaserTextureRegion,
            explosionTextureRegion;

    // timing
    private float[] backgroundOffsets = {0, 0, 0, 0, 0};
    private float backgroundMaxScrollingSpeed;
    private float enemySpawnTimer = 0;

    // world parameters
    private final float WORLD_HEIGHT = 128;
    private final float WORLD_WIDTH = Gdx.graphics.getWidth() * WORLD_HEIGHT / Gdx.graphics.getHeight();;
    private final float TOUCH_MOVEMENT_THRESHOLD = 0.5F;
    private GameSettings gameSettings;

    // game objects
    private PlayerSpaceShip playerSpaceShip;
    private LinkedList<EnemySpaceShip> enemySpaceShipList;
    private LinkedList<LaserBullet> playerLaserList;
    private LinkedList<LaserBullet> enemyLaserList;
    private LinkedList<Explosion> explosionList;

    // game data
    private int score = 0;
    private int nbEnemiesDestroyed = 0;
    BitmapFont font;
    float hudVerticalMargin, hudLeftX, hudRightX, hudCentreX, hudRow1Y, hudRow2Y, hudSectionWidth;

    GameScreen() {

        camera = new OrthographicCamera();
        viewport = new StretchViewport(WORLD_WIDTH, WORLD_HEIGHT, camera);

        initGameSettings();
        initTextures();
        initGameObjects();

        batch = new SpriteBatch();
        prepareHUD();

        SoundPlayer.level1(true);
    }

    private void initGameSettings() {
        gameSettings = new GameSettings();
    }

    private void prepareHUD() {
        // create bitmap font from otf
        FreeTypeFontGenerator fontGenerator = new FreeTypeFontGenerator(Gdx.files.internal("fonts/Azonix.otf"));
        FreeTypeFontGenerator.FreeTypeFontParameter fontParameter = new FreeTypeFontGenerator.FreeTypeFontParameter();
        fontParameter.size = 44;
        fontParameter.borderWidth = 4F;
        fontParameter.color = new Color(1,1,1,0.6F);
        fontParameter.borderColor = new Color(0,0,0, 0F);

        font = fontGenerator.generateFont(fontParameter);

        // scale font to fit world
        font.getData().setScale(0.08F);

        // calculate hud margins
        hudVerticalMargin = font.getCapHeight() / 2;
        hudLeftX = hudVerticalMargin;
        hudRightX = WORLD_WIDTH * 2 / 3 - hudLeftX;
        hudCentreX = WORLD_WIDTH / 3;
        hudRow1Y = WORLD_HEIGHT - hudVerticalMargin;
        hudRow2Y = hudRow1Y - hudVerticalMargin - font.getCapHeight();
        hudSectionWidth = WORLD_WIDTH / 3;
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
        backgroundMaxScrollingSpeed = WORLD_HEIGHT / 2;

        // spaceship textures
        playerShipTextureRegion = textureAtlas.findRegion("SpaceShip");
        enemyShipTextureRegion = textureAtlas.findRegion("EnemySpaceShip");
        enemyShipTextureRegion.flip(false, true);

        playerShieldTextureRegion = textureAtlas.findRegion("ShieldBlue");
        enemyShieldTextureRegion = textureAtlas.findRegion("ShieldEnemyRed");

        basicLaserTextureRegion = textureAtlas.findRegion("BulletBlue");
        enemyLaserTextureRegion = textureAtlas.findRegion("BulletRed");

        explosionTextureRegion = textureAtlas.findRegion("Explosion2");
    }

    private void initGameObjects() {
        playerSpaceShip = new PlayerSpaceShip(WORLD_WIDTH / 2F,WORLD_HEIGHT / 4F,7, 7, 70, 6,
                1F, 4, gameSettings.playerLaserMovementSpeed, gameSettings.playerTimeBetweenShots,
                playerShipTextureRegion, playerShieldTextureRegion, basicLaserTextureRegion);
        enemySpaceShipList = new LinkedList<>();

        playerLaserList = new LinkedList<>();
        enemyLaserList = new LinkedList<>();
        explosionList = new LinkedList<>();
    }

    @Override
    public void show() {

    }

    @Override
    public void render(float deltaTime) {
        batch.begin();

        // scrolling background
        renderBackground(deltaTime);

        detectInput(deltaTime);
        playerSpaceShip.update(deltaTime);

        spawnEnemyShips(deltaTime);

        ListIterator<EnemySpaceShip> enemyShipListIterator = enemySpaceShipList.listIterator();

        while (enemyShipListIterator.hasNext()) {
            EnemySpaceShip enemySpaceShip = enemyShipListIterator.next();
            moveEnemies(enemySpaceShip, deltaTime);
            enemySpaceShip.update(deltaTime);
            enemySpaceShip.draw(batch);
        }

        // player ships
        playerSpaceShip.draw(batch);

        // lasers
        renderLasers(deltaTime);

        // collisions
        detectCollisions();

        // explosions
        updateAndRenderExplosions(deltaTime);

        // hud rendering
        updateAndRenderHUD();

        batch.end();
    }

    private void updateAndRenderHUD() {
        // first row
        font.draw(batch, "Score", hudLeftX, hudRow1Y, hudSectionWidth, Align.left, false);
        font.draw(batch, "Shield", hudCentreX, hudRow1Y, hudSectionWidth, Align.center, false);
        font.draw(batch, "Lives", hudRightX, hudRow1Y, hudSectionWidth, Align.right, false);

        // second row
        font.draw(batch, String.format(Locale.getDefault(), "%06d", score), hudLeftX, hudRow2Y, hudSectionWidth, Align.left, false);
        font.draw(batch, String.format(Locale.getDefault(), "%02d", playerSpaceShip.shield), hudCentreX, hudRow2Y, hudSectionWidth, Align.center, false);
        font.draw(batch, String.format(Locale.getDefault(), "%02d", playerSpaceShip.lives), hudRightX, hudRow2Y, hudSectionWidth, Align.right, false);
    }

    private void spawnEnemyShips(float deltaTime) {
        enemySpawnTimer += deltaTime;

        if (enemySpawnTimer > gameSettings.timeBetweenEnemySpawns && enemySpaceShipList.size() < gameSettings.maxEnemiesOnScreen) {
            enemySpaceShipList.add(new EnemySpaceShip(SpazeShooturr.random.nextFloat() * (WORLD_WIDTH - 10) + 5, WORLD_HEIGHT * 3F / 4F,7, 7, 30, 2,
                    1F, 4, 50, gameSettings.enemyTimeBetweenShots,
                    enemyShipTextureRegion, enemyShieldTextureRegion, enemyLaserTextureRegion, 1F));
            enemySpawnTimer -= gameSettings.timeBetweenEnemySpawns;
        }
    }

    private void detectInput(float deltaTime) {
        float leftLimit, rightLimit, upLimit, downLimit;
        leftLimit = -playerSpaceShip.boundingBox.x;
        downLimit = -playerSpaceShip.boundingBox.y;
        rightLimit = WORLD_WIDTH - playerSpaceShip.boundingBox.x - playerSpaceShip.boundingBox.width;
        upLimit = WORLD_HEIGHT - (WORLD_HEIGHT / 3) - playerSpaceShip.boundingBox.y - playerSpaceShip.boundingBox.height;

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
            touchpoint.y += playerSpaceShip.drawingBox.height;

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

    private void moveEnemies(EnemySpaceShip enemySpaceShip, float deltaTime) {
        float leftLimit, rightLimit, upLimit, downLimit;
        leftLimit = -enemySpaceShip.boundingBox.x;
        downLimit = WORLD_HEIGHT / 2 - enemySpaceShip.boundingBox.y;
        rightLimit = WORLD_WIDTH - enemySpaceShip.boundingBox.x - enemySpaceShip.boundingBox.width;
        upLimit = WORLD_HEIGHT - enemySpaceShip.boundingBox.y - enemySpaceShip.boundingBox.height;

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

            ListIterator<EnemySpaceShip> enemySpaceShipListIterator = enemySpaceShipList.listIterator();
            while (enemySpaceShipListIterator.hasNext()) {
                EnemySpaceShip enemySpaceShip = enemySpaceShipListIterator.next();
                if (enemySpaceShip.intersects(laserBullet.boundingBox)) {
                    if (enemySpaceShip.hitAndCheckDestroyed(laserBullet)) {
                        explosionList.add(new Explosion(explosionTextureRegion, new Rectangle(enemySpaceShip.boundingBox), 1F));
                        SoundPlayer.enemyShipDown();
                        nbEnemiesDestroyed += 1;
                        if (nbEnemiesDestroyed % gameSettings.nbEnemiesToDestroy == 0) {
                            gameSettings.timeBetweenEnemySpawns *= gameSettings.enemySpawnTimeAccelerationFactor;
                            gameSettings.baseScore *= gameSettings.scoreBonusFactor;
                            playerSpaceShip.setLaserMovementSpeed(gameSettings.playerLaserMovementSpeed *= gameSettings.playerBonusFactor);
                            playerSpaceShip.setTimeBetweenShots(gameSettings.playerTimeBetweenShots /= gameSettings.playerBonusFactor);
                            gameSettings.nbEnemiesToDestroy *= gameSettings.scoreBonusFactor;
                            if (enemySpaceShipList.size() == gameSettings.maxEnemiesOnScreen) {
                                gameSettings.enemyTimeBetweenShots /= gameSettings.playerBonusFactor;
                            }
                        }
                        enemySpaceShipListIterator.remove();
                        score += gameSettings.baseScore;
                    }
                    laserIterator.remove();
                    break;
                }
            }
        }

        // for each enemy laser, check collision on player
        laserIterator = enemyLaserList.listIterator();
        while(laserIterator.hasNext()) {
            LaserBullet laserBullet = laserIterator.next();
            if (playerSpaceShip.intersects(laserBullet.boundingBox)) {
                if (playerSpaceShip.hitAndCheckDestroyed(laserBullet))
                {
                    playerSpaceShip.shield = 6;
                    --playerSpaceShip.lives;
                    SoundPlayer.playerShipDown();
                    explosionList.add(new Explosion(explosionTextureRegion, new Rectangle(playerSpaceShip.drawingBox), 2F));
                    explosionList.add(new Explosion(explosionTextureRegion, new Rectangle(playerSpaceShip.drawingBox), 1F));
                    explosionList.add(new Explosion(explosionTextureRegion, new Rectangle(playerSpaceShip.drawingBox), 0.5F));
                }
                else {
                    if (playerSpaceShip.shield != 0) {
                        SoundPlayer.playerShieldDamage();
                    } else {
                        SoundPlayer.playerShieldDown();
                    }
                }
                laserIterator.remove();
            }
        }

    }

    private void updateAndRenderExplosions(float deltaTime) {
        ListIterator<Explosion> explosionListIterator = explosionList.listIterator();
        while (explosionListIterator.hasNext()) {
            Explosion explosion = explosionListIterator.next();
            explosion.update(deltaTime);
            if (explosion.isFinished()) {
                explosionListIterator.remove();
            }
            else {
                explosion.draw(batch);
            }
        }
    }

    private void renderLasers(float deltaTime) {
        if (playerSpaceShip.canFireLaser()) {
            LaserBullet[] lasers = playerSpaceShip.fireLasers();
            for (LaserBullet laserBullet: lasers) {
                playerLaserList.add(laserBullet);
                SoundPlayer.playerShooting();
            }
        }

        ListIterator<EnemySpaceShip> enemySpaceShipListIterator = enemySpaceShipList.listIterator();
        while (enemySpaceShipListIterator.hasNext()) {
            EnemySpaceShip enemySpaceShip = enemySpaceShipListIterator.next();
            if (enemySpaceShip.canFireLaser()) {
                LaserBullet[] lasers = enemySpaceShip.fireLasers();
                for (LaserBullet laserBullet: lasers) {
                    enemyLaserList.add(laserBullet);
                }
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
                batch.draw(backgroundFilter, 0, 0, WORLD_WIDTH, WORLD_HEIGHT);
            }
            else if (layer == 4) {
                batch.draw(backgroundFilterLight, 0, 0, WORLD_WIDTH, WORLD_HEIGHT);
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
        SoundPlayer.dispose();
    }
}
