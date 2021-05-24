package com.spazeshooturr;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;

public class Explosion {

    private Animation<TextureRegion> explosionAnimation;
    private float explosionTimer;

    private Rectangle boundingBox;
    private Rectangle resizedDrawingBox;

    float resizedFactor = 1.5F;
    float resizedWidth;
    float resizedHeight;
    protected float getResizedXPos() {
        return boundingBox.x + ((boundingBox.width - resizedWidth) / 2F);
    }
    protected float getResizedYPos() {
        return boundingBox.y + ((boundingBox.height - resizedHeight) / 2F);
    }

    Explosion(TextureRegion textureRegion, Rectangle boundingBox, float totalAnimationTime) {
        this.boundingBox = boundingBox;
        this.resizedWidth = boundingBox.width * resizedFactor;
        this.resizedHeight = boundingBox.height * resizedFactor;

        // split texture
        TextureRegion[][] textureRegion2D = TextureRegion.split(textureRegion.getTexture(), 96, 96);

        // convert to 1D array
        TextureRegion[] textureRegion1D = splitAnimationTextureTo1D(textureRegion2D, 12, 1);

        explosionAnimation = new Animation<TextureRegion>(totalAnimationTime / 12, textureRegion1D);
        explosionTimer = 0;
    }

    public void update(float deltaTime) {
        explosionTimer += deltaTime;
    }

    public void draw(SpriteBatch batch) {
        batch.draw(explosionAnimation.getKeyFrame(explosionTimer),
                getResizedXPos(), getResizedYPos(),
                resizedWidth, resizedHeight);
    }

    public boolean isFinished() {
        return explosionAnimation.isAnimationFinished(explosionTimer);
    }

    private TextureRegion[] splitAnimationTextureTo1D(TextureRegion[][] textureRegion2D, int width, int height) {
        TextureRegion[] textureRegion1D = new TextureRegion[width * height];
        int index = 0;
        for (int i = 0 ; i < height ; i++ ) {
            for (int j = 0 ; j < width ; j++) {
                textureRegion1D[index] = textureRegion2D[i][j];
                ++index;
            }
        }
        return textureRegion1D;
    }
}
