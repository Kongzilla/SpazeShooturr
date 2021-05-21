package com.spazeshooturr;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public  class SpaceShip {

    // ship characteristics
    float movementSpeed; //world units per second
    int shield;

    // position & dimension
    float xPosition, yPosition; // lower-left corner
    float width, height;

    // graphics
    TextureRegion shipTextureRegion, shieldTextureRegion;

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
                     TextureRegion shipTextureRegion, TextureRegion shieldTextureRegion) {
        this.movementSpeed = movementSpeed;
        this.shield = shield;
        this.xPosition = xCenter - width/2;
        this.yPosition = yCenter - height/2;
        this.width = width;
        this.height = height;
        this.shipTextureRegion = shipTextureRegion;
        this.shieldTextureRegion = shieldTextureRegion;
        this.resizedWidth = width * resizedFactor;
        this.resizedHeight = height * resizedFactor;
    }

    public void draw(Batch batch) {
        batch.draw(shipTextureRegion, xPosition, yPosition, width, height);
        if (shield > 0) {
            batch.draw(shieldTextureRegion, getResizedXPos(), getResizedYPos(), resizedWidth, resizedHeight);
        }
    }
}
