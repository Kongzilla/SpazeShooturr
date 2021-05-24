package com.spazeshooturr;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;

public class SoundPlayer {
    private static Sound
        enemyShipDown = Gdx.audio.newSound(Gdx.files.internal("soundFX/EnemyShipDown2.mp3")),
        playerShieldDamage = Gdx.audio.newSound(Gdx.files.internal("soundFX/PlayerShieldDamage.mp3")),
        playerShieldDown = Gdx.audio.newSound(Gdx.files.internal("soundFX/PlayerShieldDown.mp3")),
        playerShipDown = Gdx.audio.newSound(Gdx.files.internal("soundFX/PlayerShipDown.mp3")),
        playerShipDown2 = Gdx.audio.newSound(Gdx.files.internal("soundFX/PlayerShipDown2.mp3")),
        playerShooting = Gdx.audio.newSound(Gdx.files.internal("soundFX/ShootingSoundShort.mp3"));

    private static Music
        mainTheme = Gdx.audio.newMusic(Gdx.files.internal("soundTracks/SpaceTheme.mp3")),
        level1 = Gdx.audio.newMusic(Gdx.files.internal("soundTracks/SpaceAttack.mp3"));

    public SoundPlayer() {
        mainTheme.setVolume(0.8F);
        mainTheme.setLooping(true);
        level1.setVolume(0.8F);
        level1.setLooping(true);
    }

    public static void dispose() {
        enemyShipDown.dispose();
        playerShieldDamage.dispose();
        playerShieldDown.dispose();
        playerShipDown.dispose();
        playerShipDown2.dispose();
        playerShooting.dispose();
        mainTheme.dispose();
        level1.dispose();
    }

    public static void enemyShipDown() {
        enemyShipDown.play(0.3F);
    }

    public static void playerShieldDamage() {
        playerShieldDamage.play(0.5F);
    }

    public static void playerShieldDown() {
        playerShieldDown.play(0.8F);
    }

    public static void playerShipDown() {
        playerShipDown.play(0.5F);
    }

    public static void playerShipDown2() {
        playerShipDown2.play(0.4F);
    }

    public static void playerShooting() {
        playerShooting.play(0.1F);
    }

    public static void mainTheme(boolean play) {
        if (play) {
            mainTheme.setVolume(0.6F);
            mainTheme.setLooping(true);
            mainTheme.play();
        } else {
            mainTheme.stop();
        }
    }

    public static void level1(boolean play) {
        if (play) {
            level1.setVolume(0.6F);
            level1.setLooping(true);
            level1.play();
        } else {
            level1.stop();
        }
    }
}
