package com.spazeshooturr;

public class ScreenNavigation {
    private SpazeShooturr gameObject;

    public ScreenNavigation(SpazeShooturr gameObject) {
        this.gameObject = gameObject;
    }

    public void mainMenu(float[] backgroundOffsets) {
        gameObject.mainMenu(backgroundOffsets);
    }

    public void level1(float[] backgroundOffsets) {
        gameObject.level1(backgroundOffsets);
    }

    public void exit() {
        gameObject.exit();
    }
}
