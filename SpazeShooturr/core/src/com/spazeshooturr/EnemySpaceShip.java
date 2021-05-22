package com.spazeshooturr;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;

public class EnemySpaceShip extends SpaceShip {

    Vector2 directionVector;
    float timeSinceLastDirectionChange = 0;
    float directionChangeFrequency = 0.75F;

    public EnemySpaceShip(float xCenter, float yCenter,
                           float width, float height,
                           float movementSpeed, int shield,
                           float laserWidth, float laserHeight,
                           float laserMovementSpeed, float timeBetweenShots,
                           TextureRegion shipTextureRegion, TextureRegion shieldTextureRegion,
                           TextureRegion laserTextureRegion, float hitboxFactor) {
        super(xCenter, yCenter, width, height, movementSpeed, shield, laserWidth, laserHeight, laserMovementSpeed, timeBetweenShots, shipTextureRegion, shieldTextureRegion, laserTextureRegion, hitboxFactor);

        directionVector = new Vector2(0, -1);
    }

    public Vector2 getDirectionVector() {
        return directionVector;
    }

    private void randomizeDirectionVector() {
        double bearing = SpazeShooturr.random.nextDouble() * 6.283185; // 0 to 2 * PI
        directionVector.x = (float)Math.sin(bearing);
        directionVector.y = (float)Math.cos(bearing);
    }

    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        timeSinceLastDirectionChange += deltaTime;
        if (timeSinceLastDirectionChange > directionChangeFrequency) {
            randomizeDirectionVector();
            timeSinceLastDirectionChange -= directionChangeFrequency;
        }
    }

    @Override
    public LaserBullet[] fireLasers() {
        LaserBullet[] laserBullet = new LaserBullet[2];
        laserBullet[0] = new LaserBullet(drawingBox.x + drawingBox.width * 0.20F, drawingBox.y + drawingBox.height * 0.5F - laserHeight,
                laserWidth, laserHeight, laserMovementSpeed, laserTextureRegion);
        laserBullet[1] = new LaserBullet(drawingBox.x + drawingBox.width * 0.80F, drawingBox.y + drawingBox.height * 0.5F - laserHeight,
                laserWidth, laserHeight, laserMovementSpeed, laserTextureRegion);

        timeSinceLastShot = 0;

        return laserBullet;
    }
}
