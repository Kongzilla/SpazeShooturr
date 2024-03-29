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

public class GameScreen extends ScrollingBgScreen {

    // graphics
    private TextureRegion playerShipTextureRegion, enemyShipTextureRegion,
            playerShieldTextureRegion, enemyShieldTextureRegion,
            basicLaserTextureRegion, enemyLaserTextureRegion,
            explosionTextureRegion;

    // timing
    private float enemySpawnTimer;

    // world parameters
    private final float TOUCH_MOVEMENT_THRESHOLD = 0.5F;
    private GameSettings gameSettings;

    // game objects
    private PlayerSpaceShip playerSpaceShip;
    private LinkedList<EnemySpaceShip> enemySpaceShipList;
    private LinkedList<LaserBullet> playerLaserList;
    private LinkedList<LaserBullet> enemyLaserList;
    private LinkedList<Explosion> explosionList;

    // game data
    private int score;
    private int nbEnemiesDestroyed;
    BitmapFont font;
    float hudVerticalMargin, hudLeftX, hudRightX, hudCentreX, hudRow1Y, hudRow2Y, hudSectionWidth;

    GameScreen(TextureAtlas textureAtlas, ScreenNavigation screenNavigation, float[] backgroundOffsets) {
        super(textureAtlas, screenNavigation, 1, backgroundOffsets);
    }

    private void initGameSettings() {
        gameSettings = new GameSettings();
    }

    private void prepareHUD() {
        // create bitmap font from otf
        FreeTypeFontGenerator fontGenerator = new FreeTypeFontGenerator(Gdx.files.internal(ConstStrings.Font.Azonix));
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

    private void initGameObjects() {
        initGameSettings();
        enemySpawnTimer = 0;
        score = 0;
        nbEnemiesDestroyed = 0;
        playerSpaceShip = new PlayerSpaceShip(WORLD_WIDTH / 2F,WORLD_HEIGHT / 4F,7, 7, 70, 6,
                1F, 4, gameSettings.playerLaserMovementSpeed, gameSettings.playerTimeBetweenShots,
                playerShipTextureRegion, playerShieldTextureRegion, basicLaserTextureRegion);
        enemySpaceShipList = new LinkedList<>();

        playerLaserList = new LinkedList<>();
        enemyLaserList = new LinkedList<>();
        explosionList = new LinkedList<>();
    }

    @Override
    protected void initObjectContents() {
        initGameObjects();
        prepareHUD();
    }

    @Override
    protected void initAdditionalTextures() {
        // spaceship textures
        playerShipTextureRegion = textureAtlas.findRegion(ConstStrings.Texture.SpaceShipPlayer1);
        enemyShipTextureRegion = textureAtlas.findRegion(ConstStrings.Texture.SpaceShipEnemy1);
        enemyShipTextureRegion.flip(false, true);

        playerShieldTextureRegion = textureAtlas.findRegion(ConstStrings.Texture.ShieldBlue);
        enemyShieldTextureRegion = textureAtlas.findRegion(ConstStrings.Texture.ShieldRed);

        basicLaserTextureRegion = textureAtlas.findRegion(ConstStrings.Texture.BulletBlue);
        enemyLaserTextureRegion = textureAtlas.findRegion(ConstStrings.Texture.BulletRed);

        explosionTextureRegion = textureAtlas.findRegion(ConstStrings.Texture.Explosion2);
    }

    @Override
    protected void renderContent(float deltaTime) {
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
    }

    @Override
    protected void clearAndReset() {

    }

    @Override
    protected void playMusic() {
        SoundPlayer.level1(true);
    }

    @Override
    protected void stopMusic() {
        SoundPlayer.level1(false);
    }

    @Override
    protected void defaultChangeScreen() {
        screenNavigation.mainMenu(backgroundOffsets);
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
                            increaseDifficulty();
                        }
                        enemySpaceShipListIterator.remove();
                        score += gameSettings.scoreKillValue;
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
                    if (playerSpaceShip.lives <= 0) {
                        screenNavigation.mainMenu(backgroundOffsets);
                    } else {
                        explosionList.add(new Explosion(explosionTextureRegion, new Rectangle(playerSpaceShip.drawingBox), 2F));
                        explosionList.add(new Explosion(explosionTextureRegion, new Rectangle(playerSpaceShip.drawingBox), 1F));
                        explosionList.add(new Explosion(explosionTextureRegion, new Rectangle(playerSpaceShip.drawingBox), 0.5F));
                    }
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

    private void increaseDifficulty() {
        gameSettings.increaseTimeBetweenEnemySpawns();
        gameSettings.increaseScoreKillValue();
        playerSpaceShip.setLaserMovementSpeed(gameSettings.increasePlayerLaserMovementSpeed());
        playerSpaceShip.setTimeBetweenShots(gameSettings.increasePlayerTimeBetweenShots());
        gameSettings.increaseNbEnemiesToDestroy();
        if (enemySpaceShipList.size() == gameSettings.maxEnemiesOnScreen) {
            gameSettings.increaseEnemyTimeBetweenShots();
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

    @Override
    public void dispose() {
        SoundPlayer.level1(false);
    }
}
