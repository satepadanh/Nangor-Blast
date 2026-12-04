package nangorblast.core;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.random.RandomGenerator;
import java.util.IdentityHashMap;
import java.util.Map;
import nangorblast.block.Block;
import nangorblast.block.DestructibleBlock;
import nangorblast.player.Player;
import nangorblast.map.GameMap;
import nangorblast.enemy.Enemy;
import nangorblast.enemy.NormalEnemy;
import nangorblast.enemy.BossEnemy;
import nangorblast.enemy.Draco;
import nangorblast.enemy.PatrolMovement;
import nangorblast.enemy.ChaseMovement;
import nangorblast.bomb.Bomb;
import nangorblast.bomb.BombType;
import nangorblast.bomb.Explosion;
import nangorblast.bomb.BombFactory;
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
    private final Map<Explosion, Long> explosionIds = new IdentityHashMap<>();
    private final Map<Explosion, Set<Enemy>> explosionEnemyHits = new IdentityHashMap<>();
    private final Map<Explosion, Integer> explosionBossDamage = new IdentityHashMap<>();
    private final Map<Explosion, Player> explosionSlotOwners = new IdentityHashMap<>();
    private final Set<Bomb> reservedBombs = new HashSet<>();
    private long nextExplosionId = 1L;
    private final RandomGenerator random = RandomGenerator.getDefault();
    private final List<PowerUp> powerUps = new ArrayList<>();
    private int score;
    private double remainingTime;
    private double movementCooldown;
    private boolean respawnPending;
    private long nextEnemyContactId = -1L;
    private boolean winBonusAwarded = false;
    private long nextBossContactId = -1_000_000L;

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
            if (enemy.isAlive()) {
                enemy.update(dt);
            }
        }
        updateBombs(dt);
    }

    private void updateBombs(double dt) {
        for (Explosion explosion : explosions) {
            explosion.tick(dt);
            if (!explosion.isActive()) {
                Player owner = explosionSlotOwners.remove(explosion);
                if (owner != null) {
                    owner.releaseBombSlot();
                }
            }
        }
        explosions.removeIf(e -> !e.isActive());
        explosionIds.keySet().removeIf(e -> !e.isActive());
        explosionEnemyHits.keySet().removeIf(e -> !e.isActive());
        explosionBossDamage.keySet().removeIf(e -> !e.isActive());
        ArrayDeque<Bomb> ready = new ArrayDeque<>();
        for (Bomb b : bomb) {
            if (!b.isActive()) {
                continue;
            }
            boolean hitByExplosion = false;
            for (Explosion explosion : explosions) {
                if (explosion.isActive()
                        && explosion.covers(b.getPosition())) {
                    hitByExplosion = true;
                    break;
                }
            }
            if (hitByExplosion) {
                ready.addLast(b);
                continue;
            }
            b.tick(dt);
          if (b.isReadyToExplode()) {
              ready.addLast(b);
          } 
        }
        triggerBombs(ready);
        checkExplosionEnemyDamage();
        checkExplosionDamage();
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
        for (Enemy enemy : enemies) {
            if (enemy instanceof BossEnemy && enemy.isAlive() && destination.equals(enemy.getPosition())) {
                applyPlayerDamage(nextBossContactId--);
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
        checkExplosionDamage();
        if (player.getPosition().equals(destination)) {
            collectPowerUpAt(destination);
        }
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
        draco.setGame(this);
        enemies.add(draco);
    }

    public boolean placeBomb() {
        if (player == null || player.getLives() <= 0 || respawnPending) {
            return false;
        }
        Position position = player.getPosition();
        if (!map.isWalkable(position) || isOccupied(position)) {
            return false;
        }
        if (!player.tryReserveBombSlot()) {
            return false;
        }
        try {
            Bomb newBomb = BombFactory.of(player.getSelectedBomb()).create(position, player);
            bomb.add(newBomb);
            reservedBombs.add(newBomb);
            return true;
        } catch (RuntimeException e) {
            player.releaseBombSlot();
            throw e;
        }
    }

    public boolean detonateRemoteBombs() {
        ArrayDeque<Bomb> ready = new ArrayDeque<>();
        for (Bomb b : bomb) {
            if (b.isActive() && b.getType() == BombType.REMOTE && b.getOwner() == player) {
                ready.addLast(b);
            }
        }
        if (ready.isEmpty()) {
            return false;
        }
        triggerBombs(ready);
        checkExplosionDamage();
        return true;
    }

    private void triggerBombs(ArrayDeque<Bomb> queue) {
        while (!queue.isEmpty()) {
            Bomb current = queue.removeFirst();
            if (!current.isActive()) {
                continue;
            }
            current.deactivate();
            Explosion explosion = Explosion.spread(current, map);
            explosions.add(explosion);
            if (reservedBombs.remove(current)) {
                explosionSlotOwners.put(explosion, current.getOwner());
            }
            long activationId = nextExplosionId++;
            explosionIds.put(explosion, activationId);
            explosionBossDamage.put(explosion, current.getBossDamage());
            for (Block block : explosion.getDestroyedBlocks()) {
                if (block instanceof DestructibleBlock destructible) {
                    spawnPowerUpFromBlock(block.gePosition(), destructible, random);
                }
            }
            for (Bomb other : bomb) {
                if (other.isActive() && explosion.getArea().contains(other.getPosition())) {
                    queue.addLast(other);
                }
            }
        }
        bomb.removeIf(b -> !b.isActive());
        checkExplosionEnemyDamage();
    }

    private void checkExplosionDamage() {
        if (player == null || player.getLives() <= 0) {
            return;
        }
        for (Explosion explosion : explosions) {
            if (explosion.covers(player.getPosition())) {
                Long id = explosionIds.get(explosion);
                if (id != null) {
                    applyPlayerDamage(id);
                }
            }
        }
    }

    private void checkExplosionEnemyDamage() {
        for (Explosion explosion : explosions) {
            if (!explosion.isActive()) {
                continue;
            }
            Set<Enemy> hitEnemies = explosionEnemyHits.computeIfAbsent(explosion, e -> new HashSet<>());
            for (Enemy enemy : enemies) {
                if (!enemy.isAlive()) {
                    continue;
                }
                if (!explosion.covers(enemy.getPosition())) {
                    continue;
                }
                if (hitEnemies.contains(enemy)) {
                    continue;
                }
                if (enemy instanceof BossEnemy boss && !boss.isVulnerable()) {
                    continue;
                }
                int damage = enemy instanceof BossEnemy ? explosionBossDamage.getOrDefault(explosion, 1) : 1;
                int previousHealth = enemy.getHealth();
                enemy.takeDamage(damage);
                if (enemy.getHealth() == previousHealth) {
                    continue;
                }
                hitEnemies.add(enemy);
                if (!enemy.isAlive()) {
                    score += enemy.getScoreValue();
                }
            }
        }
    }

    public boolean hasCompletedMap() {
        if (player == null || map == null || player.getLives() <= 0 || remainingTime <= 0) {
            return false;
        }
        if (!player.getPosition().equals(map.getExitPosition())) {
            return false;
        }
        for (Enemy enemy : enemies) {
            if (enemy.isAlive()) {
                return false;
            }
        }
        return true;
    }

    public void awardWinBonus() {
        if (winBonusAwarded || !hasCompletedMap()) {
            return;
        }
        int lifeBonus = player.getLives() * 100;
        int timeBonus = (int) Math.floor(remainingTime) * 10;
        score += lifeBonus + timeBonus;
        winBonusAwarded = true;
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
