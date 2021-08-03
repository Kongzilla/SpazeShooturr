package com.spazeshooturr;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;

public class SoundPlayer {
    private static final Sound
        enemyShipDown = Gdx.audio.newSound(Gdx.files.internal(ConstStrings.SoundFX.ShipDown3)),
        playerShieldDamage = Gdx.audio.newSound(Gdx.files.internal(ConstStrings.SoundFX.ShieldDamage)),
        playerShieldDown = Gdx.audio.newSound(Gdx.files.internal(ConstStrings.SoundFX.ShieldDown)),
        playerShipDown = Gdx.audio.newSound(Gdx.files.internal(ConstStrings.SoundFX.ShipDown1)),
        playerShipDown2 = Gdx.audio.newSound(Gdx.files.internal(ConstStrings.SoundFX.ShipDown2)),
        playerShooting = Gdx.audio.newSound(Gdx.files.internal(ConstStrings.SoundFX.Shooting2));

    private static final Music
        mainTheme = Gdx.audio.newMusic(Gdx.files.internal(ConstStrings.BgMusic.Theme)),
        level1 = Gdx.audio.newMusic(Gdx.files.internal(ConstStrings.BgMusic.Level1)),
        mainMenu = Gdx.audio.newMusic(Gdx.files.internal(ConstStrings.BgMusic.MainMenu));

    public SoundPlayer() {
        mainTheme.setVolume(0.8F);
        mainTheme.setLooping(true);
        level1.setVolume(0.8F);
        level1.setLooping(true);
        mainMenu.setVolume(0.6F);
        mainMenu.setLooping(true);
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
        mainMenu.dispose();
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

    public static void mainMenu(boolean play) {
        if (play) {
            mainMenu.setVolume(0.6F);
            mainMenu.setLooping(true);
            mainMenu.play();
        } else {
            mainMenu.stop();
        }
    }
}
