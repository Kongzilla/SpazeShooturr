package com.spazeshooturr;

public class GameSettings {

    public GameSettings() {
    }

    public GameSettings(float timeBetweenEnemySpawns, float enemySpawnTimeAccelerationFactor,
                        float playerLaserMovementSpeed, float playerTimeBetweenShots, float enemyTimeBetweenShots, int baseScore,
                        float scoreBonusFactor, float playerBonusFactor, int nbEnemiesToDestroy, int maxEnemiesOnScreen, int globalLevel) {
        this.timeBetweenEnemySpawns = timeBetweenEnemySpawns;
        this.enemySpawnTimeAccelerationFactor = enemySpawnTimeAccelerationFactor;
        this.playerLaserMovementSpeed = playerLaserMovementSpeed;
        this.playerTimeBetweenShots = playerTimeBetweenShots;
        this.enemyTimeBetweenShots = enemyTimeBetweenShots;
        this.baseScore = baseScore;
        this.scoreBonusFactor = scoreBonusFactor;
        this.playerBonusFactor = playerBonusFactor;
        this.nbEnemiesToDestroy = nbEnemiesToDestroy;
        this.maxEnemiesOnScreen = maxEnemiesOnScreen;
    }

    public float timeBetweenEnemySpawns = 1.5F;
    public float enemySpawnTimeAccelerationFactor = 0.9F;
    public float playerLaserMovementSpeed = 100;
    public float playerTimeBetweenShots = 0.2F;
    public float enemyTimeBetweenShots = 1.2F;
    public int baseScore = 50;
    public float scoreBonusFactor = 1.2F;
    public float playerBonusFactor = 1.05F;
    public int nbEnemiesToDestroy = 10;
    public int maxEnemiesOnScreen = 15;
}
