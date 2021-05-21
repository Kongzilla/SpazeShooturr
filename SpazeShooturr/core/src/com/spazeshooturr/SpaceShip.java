package com.spazeshooturr;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public abstract class SpaceShip {

    // ship characteristics
    float movementSpeed; //world units per second
    int shield;

    // position & dimension
    float xPosition, yPosition; // lower-left corner
    float width, height;

    // laser information
    float laserWidth, laserHeight;
    float laserMovementSpeed;
    float timeBetweenShots;
    float timeSinceLastShot = 0;

    // graphics
    TextureRegion shipTextureRegion, shieldTextureRegion, laserTextureRegion;

    // resized values
    float resizedFactor = 1.3F;
    float resizedWidth;
    float resizedHeight;
    protected float getResizedXPos() {
        return xPosition + ((width - resizedWidth) / 2F);
    }
    protected float getResizedYPos() {
        return yPosition + ((height - resizedHeight) / 2F);
    }

    public SpaceShip(float xCenter, float yCenter,
                     float width, float height,
                     float movementSpeed, int shield,
                     float laserWidth, float laserHeight,
                     float laserMovementSpeed, float timeBetweenShots,
                     TextureRegion shipTextureRegion, TextureRegion shieldTextureRegion,
                     TextureRegion laserTextureRegion) {
        this.movementSpeed = movementSpeed;
        this.shield = shield;
        this.xPosition = xCenter - width/2;
        this.yPosition = yCenter - height/2;
        this.width = width;
        this.height = height;
        this.laserWidth = laserWidth;
        this.laserHeight = laserHeight;
        this.laserMovementSpeed = laserMovementSpeed;
        this.timeBetweenShots = timeBetweenShots;
        this.shipTextureRegion = shipTextureRegion;
        this.shieldTextureRegion = shieldTextureRegion;
        this.laserTextureRegion = laserTextureRegion;
        this.resizedWidth = width * resizedFactor;
        this.resizedHeight = height * resizedFactor;
    }

    public void update(float deltaTime) {
        timeSinceLastShot += deltaTime;
    }

    public boolean canFireLaser() {
        return timeSinceLastShot - timeBetweenShots >= 0;
    }

    public abstract LaserBullet[] fireLasers();

    public void draw(Batch batch) {
        batch.draw(shipTextureRegion, xPosition, yPosition, width, height);
        if (shield > 0) {
            batch.draw(shieldTextureRegion, getResizedXPos(), getResizedYPos(), resizedWidth, resizedHeight);
        }
    }
}
