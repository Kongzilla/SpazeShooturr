package com.spazeshooturr;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;

public class LaserBullet {

    // position and dimensions
    float xPosition, yPosition; // bottom center of the laser
    float width, height;

    // laser physical characteristics
    float movementSpeed; // world units per second

    // graphics
    TextureRegion textureRegion;

    public LaserBullet(float xPosition, float yPosition, float width, float height, float movementSpeed, TextureRegion textureRegion) {
        this.xPosition = xPosition;
        this.yPosition = yPosition;
        this.width = width;
        this.height = height;
        this.movementSpeed = movementSpeed;
        this.textureRegion = textureRegion;
    }

    public void draw(Batch batch) {
        batch.draw(textureRegion, xPosition - width / 2, yPosition, width, height);
    }

    public Rectangle getBoundingBox() {
        return new Rectangle(xPosition, yPosition, width, height);
    }
}
