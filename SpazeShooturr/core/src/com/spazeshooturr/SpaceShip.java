package com.spazeshooturr;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.math.Rectangle;

public abstract class SpaceShip {

    // ship characteristics
    float movementSpeed; //world units per second
    int shield;

    // position & dimension
    Rectangle drawingBox;
    Rectangle boundingBox;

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
        return drawingBox.x + ((drawingBox.width - resizedWidth) / 2F);
    }
    protected float getResizedYPos() {
        return drawingBox.y + ((drawingBox.height - resizedHeight) / 2F);
    }

    float resizedHitboxFactor;
    float resizedHitboxWidth;
    float resizedHitboxHeight;
    protected float getResizedXHitbox() {
        return drawingBox.x + ((drawingBox.width - resizedHitboxWidth) / 2F);
    }
    protected float getResizedYHitbox() {
        return drawingBox.y + ((drawingBox.height - resizedHitboxHeight) / 2F);
    }


    public SpaceShip(float xCenter, float yCenter,
                     float width, float height,
                     float movementSpeed, int shield,
                     float laserWidth, float laserHeight,
                     float laserMovementSpeed, float timeBetweenShots,
                     TextureRegion shipTextureRegion, TextureRegion shieldTextureRegion,
                     TextureRegion laserTextureRegion, float hitboxFactor) {
        this.movementSpeed = movementSpeed;
        this.shield = shield;

        this.laserWidth = laserWidth;
        this.laserHeight = laserHeight;
        this.laserMovementSpeed = laserMovementSpeed;
        this.timeBetweenShots = timeBetweenShots;

        this.shipTextureRegion = shipTextureRegion;
        this.shieldTextureRegion = shieldTextureRegion;
        this.laserTextureRegion = laserTextureRegion;

        this.resizedHitboxFactor = hitboxFactor;
        this.resizedWidth = width * resizedFactor;
        this.resizedHeight = height * resizedFactor;
        this.resizedHitboxWidth = width * resizedHitboxFactor;
        this.resizedHitboxHeight = height * resizedHitboxFactor;

        this.drawingBox = new Rectangle(xCenter - width/2, yCenter - height/2, width, height);
        this.boundingBox = new Rectangle(getResizedXHitbox(), getResizedYHitbox(), resizedHitboxWidth, resizedHitboxHeight);
    }

    protected void setHitboxFactor(float newFactor) {
        resizedHitboxFactor = newFactor;
        this.resizedHitboxWidth =  drawingBox.width * resizedHitboxFactor;
        this.resizedHitboxHeight = drawingBox.height * resizedHitboxFactor;
        this.boundingBox = new Rectangle(getResizedXHitbox(), getResizedYHitbox(), resizedHitboxWidth, resizedHitboxHeight);
    }

    public void update(float deltaTime) {
        boundingBox.set(getResizedXHitbox(), getResizedYHitbox(), resizedHitboxWidth, resizedHitboxHeight);
        timeSinceLastShot += deltaTime;
    }

    public boolean canFireLaser() {
        return timeSinceLastShot - timeBetweenShots >= 0;
    }

    public abstract LaserBullet[] fireLasers();

    public boolean intersects(Rectangle otherRectangle) {
        return boundingBox.overlaps(otherRectangle);
    }

    public boolean hitAndCheckDestroyed(LaserBullet laser) {
        if (shield > 0) {
            --shield;
            return false;
        }
        return true;
    }

    public void translate(float xChange, float yChange) {
        drawingBox.setPosition(drawingBox.x + xChange, drawingBox.y + yChange);
    }

    public void draw(Batch batch) {
        batch.draw(shipTextureRegion, drawingBox.x, drawingBox.y, drawingBox.width, drawingBox.height);
        if (shield > 0) {
            batch.draw(shieldTextureRegion, getResizedXPos(), getResizedYPos(), resizedWidth, resizedHeight);
        }
    }
}
