package nangorblast.core;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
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
    private final List<Enemy> enemies = new ArrayList<>();
    private final List<Bomb> bomb = new ArrayList<>();
    private final List<Explosion> explosions = new ArrayList<>();
    private final List<PowerUp> powerUps = new ArrayList<>();
    private int score;
    private double remainingTime;
    private double movementCooldown;

    public Game() {
    }

    public Game(GameMap map, double baseSpeed) {
        this.map = Objects.requireNonNull(map, "map");
        this.player = new Player(map.getPlayerSpawn(), baseSpeed);
        this.remainingTime = 300;
    }

    public void updatePlayerTimers(double dt) {
        player.update(dt);
        movementCooldown = Math.max(0, movementCooldown - dt);
    }

    public void movePlayer(Direction direction) {
        if (player == null || player.getLives() == 0 || movementCooldown > 0) {
            return;
        }
        Position destination = player.getPosition().move(direction);
        if (!map.isWalkable(destination)
                || enemies.stream().anyMatch(enemy -> enemy.isAlive() && destination.equals(enemy.getPosition()))
                || bomb.stream().anyMatch(activeBomb -> activeBomb.occupies(destination))) {
            return;
        }
        movementCooldown = 1.0 / player.getSpeed();
        completePlayerMove(destination, direction);
    }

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
