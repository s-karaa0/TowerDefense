package org.example.towerdefense.Wave;

import javafx.scene.image.Image;
import org.example.towerdefense.Game;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

public class WaveManager {
    private static Game game;
    private static List<Wave> waves = new ArrayList<>();
    private List<Wave> activeWaves = new ArrayList<>();

    private int waveIndex = 0;
    private int group = 0;
    private boolean endOfAllWaves = false;

    private static final List <Image> BossEnemy = new ArrayList<>();
    private int bossindex = 0;

    private static WaveManager waveManager;

    private WaveManager(){
        waveManager = this;
    }



    private int enemyId = 0;

    public WaveManager(Game game, List<Wave> waves) {
        this.game = game;
        this.waves = waves;
    }

    public static WaveManager getInstance() {
        if (waveManager == null) {
            waveManager = new WaveManager(game, waves);
        }

        return waveManager;
    }

    public void triggerNextWave() {
        startNextWave();
    }

    public void startNextWave() {
        group++;
        // if the Index of the current wave >= the list of all Waves
        if (waveIndex >= waves.size()) {
            System.out.println("All waves finished");
            endOfAllWaves = true;
            return;
        }

        // Iterate all waves, then add to active waves if same group
        for (Wave wave : waves) {
            if (wave.getWaveGroup() == group) {
                activeWaves.add(wave);
                wave.setSpawned(0);
                wave.setSpawnTimer(0);
                // if its the last wave, then the if from above cancels any new one
                waveIndex = wave.getWaveID();
                wave.setFinished(false);
            }
        }
    }
/**
    public void update(double dt) {
        if (!endOfAllWaves) {
            for (int i = 0; i < activeWaves.size(); i++) {
                Wave wave = activeWaves.get(i);
                List<Enemy> enemyList = game.getEnemies();

                wave.setSpawnTimer(wave.getSpawnTimer() + dt);
                // -> quasi: spawnTimer += dt;
                // spawning enemies in game
                if ((wave.getSpawnTimer() >= wave.getSpawnInterval()
                        && wave.getSpawned() < wave.getEnemyCount())) {
                    wave.setSpawnTimer(wave.getSpawnTimer() - wave.getSpawnInterval());
                    Enemy enemy = new Enemy(
                            wave.getHealth(),
                            wave.getSpeed(),
                            wave.getMoney(),
                            wave.getAttack(),
                            getEnemyId(),
                            group,
                            wave.getWaveID()
                    );
                    enemy.setEnemyType(wave.getEnemyType());

                    enemy.setImageView(wave.getImage());
                    enemy.getView().setLayoutX(-100);
                    enemy.getView().setLayoutY(-100);

                    game.addEnemy(enemy);
                    enemy.getView().setLayoutX(0);
                    enemy.getView().setLayoutY(0);
                    wave.setSpawned(wave.getSpawned() + 1);
                }

                // iterates all existing enemies, and if those enemies are dead, gives the info to the wave
                for (Enemy e : enemyList) {
                    if (e.getWaveID() == wave.getWaveID() && !e.getLifeStatus()) {
                        wave.setActiveEnemies(wave.getActiveEnemies() - 1);
                    }
                }
                // if the wave now has no enemies left, sets end of wave
                if (wave.getActiveEnemies() == 0) {
                    wave.setFinished(true);
                }

                if (wave.getSpawned() >= wave.getEnemyCount() && wave.isFinished()) {
                    activeWaves.remove(wave);

                    System.out.println("end of " + wave.getWaveID() + "th wave");
                    System.out.println("---*---");
                    System.out.println(" ");
                    System.out.println(" ");
                }

                if (activeWaves.isEmpty()) {
                    startNextWave();
                }
            }
        }
    }
 **/

public void update(double dt) {
    if (endOfAllWaves) return;

    List<Enemy> enemyList = game.getEnemies();

    Iterator<Wave> iterator = activeWaves.iterator();
    while (iterator.hasNext()) {
        Wave wave = iterator.next();

        wave.setSpawnTimer(wave.getSpawnTimer() + dt);

        // spawning enemies in game
        if (wave.getSpawnTimer() >= wave.getSpawnInterval()
                && wave.getSpawned() < wave.getEnemyCount()) {
            wave.setSpawnTimer(wave.getSpawnTimer() - wave.getSpawnInterval());
            Enemy enemy = new Enemy(
                    wave.getHealth(),
                    wave.getSpeed(),
                    wave.getMoney(),
                    wave.getAttack(),
                    getEnemyId(),
                    group,
                    wave.getWaveID()
            );
            enemy.setEnemyType(wave.getEnemyType());
            enemy.setImageView(wave.getImage());
            enemy.getView().setLayoutX(0);
            enemy.getView().setLayoutY(0);

            game.addEnemy(enemy);
            wave.setSpawned(wave.getSpawned() + 1);
        }

        // wave is over: everything spawned and none of its enemies is still in the game
        boolean allSpawned = wave.getSpawned() >= wave.getEnemyCount();
        boolean enemiesLeft = false;
        for (Enemy e : enemyList) {
            if (e.getWaveID() == wave.getWaveID()) {
                enemiesLeft = true;
                break;
            }
        }

        if (allSpawned && !enemiesLeft) {
            wave.setFinished(true);
            iterator.remove();

            System.out.println("end of " + wave.getWaveID() + "th wave");
            System.out.println("---*---");
            System.out.println(" ");
            System.out.println(" ");
        }
    }

    // whole group done -> start the next group automatically
    if (activeWaves.isEmpty()) {
        startNextWave();
    }
}

    public void resetAllWaves() {
        waveIndex = 0;
        endOfAllWaves = false;
        activeWaves.clear();
        group = 0;
        enemyId = 0;
        for (Wave w : waves) {
            w.setSpawned(0);
            w.setSpawnTimer(0);
            w.setFinished(false);
            w.setActiveEnemies(w.getEnemyCount());
        }
        System.out.println(" ---------- reset ---------- ");
    }

    public int getEnemyId() {
        ++enemyId;
        return enemyId;
    }

    public int groupEnemyCount() {
        Wave wave = null;
        int groupEnemyCount = 0;
        for(int i=0; i<activeWaves.size(); i++){
            wave = activeWaves.get(i);
            if (wave.getGroup() == group){
                for (int j = 0; j < wave.getEnemyCount(); j++){
                    groupEnemyCount++;
                }
            }
        }
        return  groupEnemyCount;
    }

    public int waveEnemyCount() {
        Wave wave = null;
        int currentEnemyCount = 0;
        for (int i = 0; i < activeWaves.size(); i++) {
            wave = activeWaves.get(i);
            if (wave.getGroup() == group) {
                currentEnemyCount += wave.getSpawned();
            }
        }
        return currentEnemyCount;
    }

    public boolean getEndOfAllWaves() {
        return endOfAllWaves;
    }

    public Game getGame() {
        return game;
    }

    public List<Wave> getWaves() {
        return waves;
    }

    public void setWaves(List<Wave> waves) {
        this.waves = waves;
    }

    public List<Wave> getActiveWaves() {
        return activeWaves;
    }

    public void setActiveWaves(List<Wave> activeWaves) {
        this.activeWaves = activeWaves;
    }

    public int getWaveIndex() {
        return waveIndex;
    }

    public void setWaveIndex(int waveIndex) {
        this.waveIndex = waveIndex;
    }

    public int getGroup() {
        return group;
    }

    public void setGroup(int group) {
        this.group = group;
    }

    public boolean isEndOfAllWaves() {
        return endOfAllWaves;
    }

    public void setEndOfAllWaves(boolean endOfAllWaves) {
        this.endOfAllWaves = endOfAllWaves;
    }

    public static WaveManager getWaveManager() {
        return waveManager;
    }

    public static void setWaveManager(WaveManager waveManager) {
        WaveManager.waveManager = waveManager;
    }

    public void setEnemyId(int enemyId) {
        this.enemyId = enemyId;
    }

}
