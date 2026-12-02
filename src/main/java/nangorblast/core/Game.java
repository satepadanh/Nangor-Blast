package nangorblast.core;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.random.RandomGenerator;
import nangorblast.block.Block;
import nangorblast.block.DestructibleBlock;
import nangorblast.player.Player;
import nangorblast.map.GameMap;
import nangorblast.enemy.Enemy;
import nangorblast.bomb.Bomb;
import nangorblast.bomb.BombType;
import nangorblast.bomb.Explosion;
import nangorblast.powerups.PowerUp;
import nangorblast.powerups.PowerUpType;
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
    private boolean respawnPending;

    public Game() {
    }

    public Game(GameMap map, double baseSpeed) {
        this.map = Objects.requireNonNull(map, "map");
        this.player = new Player(map.getPlayerSpawn(), baseSpeed);
        this.remainingTime = 300;
        powerUps.add(new PowerUp(new Position(2, 1), PowerUpType.REMOTE_DETONATOR));
    }

    public void update(double dt) {
        updatePlayerTimers(dt);
        remainingTime = Math.max(0, remainingTime - dt);
    }

    public void updatePlayerTimers(double dt) {
        player.update(dt);
        movementCooldown = Math.max(0, movementCooldown - dt);
        if (respawnPending) {
            tryRespawnPlayer();
        }
    }

    public void movePlayer(Direction direction) {
        if (player == null || player.getLives() == 0 || respawnPending || movementCooldown > 0) {
            return;
        }
        Position destination = player.getPosition().move(direction);
        if (!map.isWalkable(destination) || isOccupied(destination)) {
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

    public boolean applyPlayerDamage(long activationId) {
        if (player == null || respawnPending || !player.takeDamage(activationId)) {
            return false;
        }
        if (player.getLives() > 0) {
            respawnPending = true;
            tryRespawnPlayer();
        }
        return true;
    }

    public Position findRespawnPosition() {
        if (map == null) {
            return null;
        }
        Position spawn = map.getPlayerSpawn();
        var queue = new ArrayDeque<Position>();
        Set<Position> visited = new HashSet<>();
        queue.add(spawn);
        visited.add(spawn);

        while (!queue.isEmpty()) {
            Position tile = queue.remove();
            if (map.isWalkable(tile) && !isOccupied(tile)) {
                return tile;
            }
            for (Direction direction : Direction.values()) {
                Position next = tile.move(direction);
                if (map.isWalkable(next) && visited.add(next)) {
                    queue.add(next);
                }
            }
        }
        return null;
    }

    private boolean isOccupied(Position tile) {
        return enemies.stream().anyMatch(enemy -> enemy.isAlive() && tile.equals(enemy.getPosition()))
                || bomb.stream().anyMatch(activeBomb -> activeBomb.occupies(tile));
    }

    private void tryRespawnPlayer() {
        Position destination = findRespawnPosition();
        if (destination != null) {
            player.respawn(destination);
            movementCooldown = 0;
            respawnPending = false;
        }
    }

    public boolean hitBlock(Position position, BombType type, RandomGenerator random) {
        Block block = map.getBlockAt(position);
        if (block == null || !block.onHit(type) || !map.removeBlock(position)) {
            return false;
        }

        if (block instanceof DestructibleBlock destructible) {
            spawnPowerUpFromBlock(position, destructible, random);
        }
        return true;
    }

    public void spawnPowerUpFromBlock(
            Position position, DestructibleBlock block, RandomGenerator random) {
        block.getHiddenPowerUp()
                .or(() -> PowerUp.rollDrop(position, random))
                .ifPresent(powerUps::add);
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
