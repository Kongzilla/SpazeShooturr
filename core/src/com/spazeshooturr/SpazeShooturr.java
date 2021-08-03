package com.spazeshooturr;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.utils.ScreenUtils;
import com.spazeshooturr.GameScreen;

import java.util.Random;

public class SpazeShooturr extends Game {
	GameScreen gameScreen;
	MainMenu mainMenuScreen;
	TextureAtlas textureAtlas;

	public static Random random = new Random();

	@Override
	public void create() {
		// set up the texture atlas
		textureAtlas = new TextureAtlas(ConstStrings.Texture.AtlasPath);
		gameScreen = new GameScreen(textureAtlas, new ScreenNavigation(this), new float[]{});
		mainMenuScreen = new MainMenu(textureAtlas, new ScreenNavigation(this), new float[]{});
		setScreen(mainMenuScreen);
	}

	@Override
	public void dispose() {
		mainMenuScreen.dispose();
		gameScreen.dispose();
		SoundPlayer.dispose();
	}

	@Override
	public void render() {
		super.render();
	}

	@Override
	public void resize(int width, int height) {
		getScreen().resize(width, height);
	}

	public void mainMenu(float[] backgroundOffsets) {
		if (backgroundOffsets.length > 0) {
			mainMenuScreen.setBackgroundOffsets(backgroundOffsets);
		}
		setScreen(mainMenuScreen);
	}

	public void level1(float[] backgroundOffsets) {
		if (backgroundOffsets.length > 0) {
			gameScreen.setBackgroundOffsets(backgroundOffsets);
		}
		setScreen(gameScreen);
	}

	public void exit() {
		Gdx.app.exit();
		System.exit(0);
	}
}
