package nangorblast.core;
import java.util.ArrayList;
import java.util.List;
import nangorblast.player.Player;
import nangorblast.map.GameMap;
import nangorblast.enemy.Enemy;
import nangorblast.bomb.Bomb;
import nangorblast.bomb.Explosion;
import nangorblast.powerups.PowerUp;
import nangorblast.utils.Direction;
import nangorblast.utils.Position;

public class Game {
    private Player player;
    private GameMap map;
    private List<Enemy> enemies;
    private List<Bomb> bomb;
    private List<Explosion> explosions;
    private final List<PowerUp> powerUps = new ArrayList<>();
    private int score;
    private double remainingTime;

    void completePlayerMove(Position destination, Direction direction) {
        player.moveTo(destination, direction);
        collectPowerUpAt(destination);
    }

    private void collectPowerUpAt(Position position) {
        for (PowerUp item : powerUps) {
            if (item.isActive() && item.getPosition().equals(position)) {
                item.apply(player);
            }
        }
        powerUps.removeIf(item -> !item.isActive());
    }

    public Player getPlayer() {
        return player;
    }

    public GameMap getMap() {
        return map;
    }

    public List<Enemy> getEnemies() {
        return enemies;
    }

    public List<Bomb> getBombs() {
        return bomb;
    }

    public List<Explosion> getExplosions() {
        return explosions;
    }

    public List<PowerUp> getPowerUps() {
        return powerUps;
    }

    public int getScore() {
        return score;
    }

    public double getRemainingTime() {
        return remainingTime;
    }
}
