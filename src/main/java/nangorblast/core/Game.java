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
import nangorblast.enemy.NormalEnemy;
import nangorblast.enemy.Draco;
import nangorblast.enemy.PatrolMovement;
import nangorblast.enemy.ChaseMovement;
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
    private static final double NORMAL_ENEMY_SPEED = 1.0;
    private static final double DRACO_SPEED = 1.0;
    private static final int NORMAL_ENEMY_SCORE = 100;
    private static final int DRACO_SCORE = 500;
    private final List<Bomb> bomb = new ArrayList<>();
    private final List<Explosion> explosions = new ArrayList<>();
    private final List<PowerUp> powerUps = new ArrayList<>();
    private int score;
    private double remainingTime;
    private double movementCooldown;
    private boolean respawnPending;
    private long nextEnemyContactId = -1L;

    public Game() {
    }

    public Game(GameMap map, double baseSpeed) {
        this.map = Objects.requireNonNull(map, "map");
        this.player = new Player(map.getPlayerSpawn(), baseSpeed);
        this.remainingTime = 300;
        powerUps.add(new PowerUp(new Position(2, 1), PowerUpType.REMOTE_DETONATOR));
        initializeEnemies();
    }

    public void update(double dt) {
        if (!Double.isFinite(dt) || dt <= 0) {
            return;
        }
        updatePlayerTimers(dt);
        remainingTime = Math.max(0, remainingTime - dt);
        if (remainingTime <= 0) {
            return;
        }
        for (Enemy enemy : enemies) {
            if (enemy instanceof NormalEnemy && enemy.isAlive()) {
                enemy.update(dt);
            }
        }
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
        if (!map.isWalkable(destination)) {
            return;
        }
        for (Enemy enemy : enemies) {
            if (enemy instanceof NormalEnemy && enemy.isAlive() && destination.equals(enemy.getPosition())) {
                handleNormalEnemyContact();
                return;
            }
        }
        if (isOccupied(destination)) {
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
        return enemies.stream().anyMatch(enemy -> enemy.isAlive() && tile.equals(enemy.getPosition())) || bomb.stream().anyMatch(activeBomb -> activeBomb.occupies(tile));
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

    public void spawnPowerUpFromBlock(Position position, DestructibleBlock block, RandomGenerator random) {
        block.getHiddenPowerUp().or(() -> PowerUp.rollDrop(position, random)).ifPresent(powerUps::add);
    }

    private void initializeEnemies() {
        List<Position> spawns = map.getEnemySpawns();
        for (int i = 0; i < spawns.size(); i++) {
            Position spawn = spawns.get(i);
            NormalEnemy enemy;
            if (i < 3) {
                List<Position> patrolPath;
                if (i == 0) {
                    patrolPath = List.of(spawn, new Position(9, 2));
                } else if (i == 1) {
                    patrolPath = List.of(spawn, new Position(12, 5));
                } else {
                    patrolPath = List.of(spawn, new Position(3, 6));
                }
                enemy = new NormalEnemy(spawn, NORMAL_ENEMY_SPEED, NORMAL_ENEMY_SCORE, new PatrolMovement(patrolPath));
            } 
            else {
                List<Position> patrolPath;
                if (i == 3) {
                    patrolPath = List.of(spawn, new Position(2, 8));
                } 
                else {
                    patrolPath = List.of(spawn, new Position(11, 8));
                }
                enemy = new NormalEnemy(spawn, NORMAL_ENEMY_SPEED, NORMAL_ENEMY_SCORE, new ChaseMovement(patrolPath));
            } 
            enemy.setGame(this);
            enemies.add(enemy);
        }
        Draco draco = new Draco(map.getBossSpawn(), DRACO_SPEED, DRACO_SCORE);
        enemies.add(draco);
    }

    public void handleNormalEnemyContact() {
        applyPlayerDamage(nextEnemyContactId--);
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
