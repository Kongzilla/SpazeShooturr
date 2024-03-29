package com.spazeshooturr;

public class GameSettings {

    public GameSettings() {
    }

    public GameSettings(float timeBetweenEnemySpawns, float enemySpawnTimeAccelerationFactor,
                        float playerLaserMovementSpeed, float playerTimeBetweenShots, float enemyTimeBetweenShots, int scoreKillValue,
                        float scoreBonusFactor, float playerBonusFactor, int nbEnemiesToDestroy, int maxEnemiesOnScreen, int globalLevel) {
        this.baseTimeBetweenEnemySpawns = timeBetweenEnemySpawns;
        this.enemySpawnTimeAccelerationFactor = enemySpawnTimeAccelerationFactor;
        this.basePlayerLaserMovementSpeed = playerLaserMovementSpeed;
        this.basePlayerTimeBetweenShots = playerTimeBetweenShots;
        this.baseEnemyTimeBetweenShots = enemyTimeBetweenShots;
        this.baseScoreKillValue = scoreKillValue;
        this.scoreBonusFactor = scoreBonusFactor;
        this.playerBonusFactor = playerBonusFactor;
        this.baseNbEnemiesToDestroy = nbEnemiesToDestroy;
        this.baseMaxEnemiesOnScreen = maxEnemiesOnScreen;
    }

    // levels
    private int globalLevel = 0;
    private int levelScoreKillValue = 0;
    private int levelPlayerLaserMovementSpeed = 0;
    private int levelPlayerTimeBetweenShots = 0;
    private int levelEnemyTimeBetweenShots = 0;
    private int levelTimeBetweenEnemySpawns = 0;
    private int levelNbEnemiesToDestroy = 0;
    private int levelMaxEnemiesOnScreen = 0;

    // base values
    private int baseScoreKillValue = 50;
    private float basePlayerLaserMovementSpeed = 100;
    private float basePlayerTimeBetweenShots = 0.2F;
    private float baseEnemyTimeBetweenShots = 1.2F;
    private float baseTimeBetweenEnemySpawns = 1.5F;
    private int baseNbEnemiesToDestroy = 10;
    private int baseMaxEnemiesOnScreen = 15;

    // values
    public int scoreKillValue = 50;
    public float playerLaserMovementSpeed = 100;
    public float playerTimeBetweenShots = 0.2F;
    public float enemyTimeBetweenShots = 1.2F;
    public float timeBetweenEnemySpawns = 1.5F;
    public int nbEnemiesToDestroy = 10;
    public int maxEnemiesOnScreen = 15;

    // multiplier factors
    public float enemySpawnTimeAccelerationFactor = 0.9F;
    public float scoreBonusFactor = 1.2F;
    public float playerBonusFactor = 1.05F;


    public void setGlobalLevel(int globalLevel) {
        this.globalLevel = globalLevel;
        levelPlayerLaserMovementSpeed = this.globalLevel;
        levelPlayerTimeBetweenShots = this.globalLevel;
        levelEnemyTimeBetweenShots = this.globalLevel;
        levelTimeBetweenEnemySpawns = this.globalLevel;
        levelNbEnemiesToDestroy = this.globalLevel;
        levelMaxEnemiesOnScreen = this.globalLevel;
    }

    public void applyAllLevels() {
        scoreKillValue = (int) (baseScoreKillValue * Math.pow(scoreBonusFactor, levelScoreKillValue));
        playerLaserMovementSpeed = (float) (basePlayerLaserMovementSpeed * Math.pow(playerBonusFactor, levelPlayerLaserMovementSpeed));
        playerTimeBetweenShots = (float) (basePlayerTimeBetweenShots / Math.pow(playerBonusFactor, levelPlayerTimeBetweenShots));
        enemyTimeBetweenShots = (float) (baseEnemyTimeBetweenShots * Math.pow(playerBonusFactor, levelEnemyTimeBetweenShots));
        timeBetweenEnemySpawns = (float) (baseTimeBetweenEnemySpawns * Math.pow(enemySpawnTimeAccelerationFactor, levelTimeBetweenEnemySpawns));
        nbEnemiesToDestroy = (int) (baseNbEnemiesToDestroy * Math.pow(scoreBonusFactor, levelNbEnemiesToDestroy));
    }

    // increase level methods

    public void increaseAllLevels() {
        increaseScoreKillValue();
        increasePlayerLaserMovementSpeed();
        increasePlayerTimeBetweenShots();
        increaseEnemyTimeBetweenShots();
        increaseTimeBetweenEnemySpawns();
        increaseNbEnemiesToDestroy();
    }

    public int increaseScoreKillValue() {
        ++levelScoreKillValue;
        return scoreKillValue *= scoreBonusFactor;
    }

    public float increasePlayerLaserMovementSpeed() {
        ++levelPlayerLaserMovementSpeed;
        return playerLaserMovementSpeed *= playerBonusFactor;
    }

    public float increasePlayerTimeBetweenShots() {
        ++levelPlayerTimeBetweenShots;
        return playerTimeBetweenShots /= playerBonusFactor;
    }

    public float increaseEnemyTimeBetweenShots() {
        ++levelEnemyTimeBetweenShots;
        return enemyTimeBetweenShots *= playerBonusFactor;
    }

    public float increaseTimeBetweenEnemySpawns() {
        ++levelTimeBetweenEnemySpawns;
        return timeBetweenEnemySpawns *= enemySpawnTimeAccelerationFactor;
    }

    public float increaseNbEnemiesToDestroy() {
        ++levelNbEnemiesToDestroy;
        return nbEnemiesToDestroy *= scoreBonusFactor;
    }


    // decrease level methods

    public void decreaseAllLevels() {
        decreaseScoreKillValue();
        decreasePlayerLaserMovementSpeed();
        decreasePlayerTimeBetweenShots();
        decreaseEnemyTimeBetweenShots();
        decreaseTimeBetweenEnemySpawns();
        decreaseNbEnemiesToDestroy();
    }


    public int decreaseScoreKillValue() {
        if (levelScoreKillValue > 0) {
            --levelScoreKillValue;
            return scoreKillValue *= scoreBonusFactor;
        }
        return scoreKillValue;
    }

    public float decreasePlayerLaserMovementSpeed() {
        if (levelPlayerLaserMovementSpeed > 0) {
            --levelPlayerLaserMovementSpeed;
            return playerLaserMovementSpeed *= playerBonusFactor;
        }
        return playerLaserMovementSpeed;
    }

    public float decreasePlayerTimeBetweenShots() {
        if (levelPlayerTimeBetweenShots > 0) {
            --levelPlayerTimeBetweenShots;
            return playerTimeBetweenShots /= playerBonusFactor;
        }
        return playerTimeBetweenShots;
    }

    public float decreaseEnemyTimeBetweenShots() {
        if (levelEnemyTimeBetweenShots > 0) {
            --levelEnemyTimeBetweenShots;
            return enemyTimeBetweenShots *= playerBonusFactor;
        }
        return enemyTimeBetweenShots;
    }

    public float decreaseTimeBetweenEnemySpawns() {
        if (levelTimeBetweenEnemySpawns > 0) {
            --levelTimeBetweenEnemySpawns;
            return timeBetweenEnemySpawns *= enemySpawnTimeAccelerationFactor;
        }
        return timeBetweenEnemySpawns;
    }

    public float decreaseNbEnemiesToDestroy() {
        if (levelNbEnemiesToDestroy > 0) {
            --levelNbEnemiesToDestroy;
            return nbEnemiesToDestroy *= scoreBonusFactor;
        }
        return nbEnemiesToDestroy;
    }
}
