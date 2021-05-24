package com.spazeshooturr;

import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class PlayerSpaceShip extends SpaceShip {

    int lives;

    public PlayerSpaceShip(float xCenter, float yCenter,
                           float width, float height,
                           float movementSpeed, int shield,
                           float laserWidth, float laserHeight,
                           float laserMovementSpeed, float timeBetweenShots,
                           TextureRegion shipTextureRegion, TextureRegion shieldTextureRegion,
                           TextureRegion laserTextureRegion) {
        super(xCenter, yCenter, width, height, movementSpeed, shield, laserWidth, laserHeight, laserMovementSpeed, timeBetweenShots, shipTextureRegion, shieldTextureRegion, laserTextureRegion, 0.6F);
        lives = 3;
    }

    public void setLaserMovementSpeed(float laserMovementSpeed) {
        this.laserMovementSpeed = laserMovementSpeed;
    }

    public void setTimeBetweenShots(float timeBetwwenShots) {
        this.timeBetweenShots = timeBetwwenShots;
    }

    @Override
    public LaserBullet[] fireLasers() {
        LaserBullet[] laserBullet = new LaserBullet[2];
        laserBullet[0] = new LaserBullet(drawingBox.x + drawingBox.width * 0.20F, drawingBox.y + drawingBox.height * 0.5F,
            laserWidth, laserHeight, laserMovementSpeed, laserTextureRegion);
        laserBullet[1] = new LaserBullet(drawingBox.x + drawingBox.width * 0.80F, drawingBox.y + drawingBox.height * 0.5F,
            laserWidth, laserHeight, laserMovementSpeed, laserTextureRegion);

        timeSinceLastShot = 0;

        return laserBullet;
    }
}
