package nangorblast.ui;
import nangorblast.core.Game;
import java.util.List;
import java.util.ArrayList;
import nangorblast.utils.Position;
import nangorblast.powerups.PowerUp;
import nangorblast.powerups.PowerUpType;
import nangorblast.map.GameMap;
import nangorblast.map.Tile;
import nangorblast.block.Block;
import nangorblast.enemy.Enemy;
import nangorblast.enemy.BossEnemy;
import nangorblast.enemy.Draco;
import nangorblast.enemy.AttackPattern;
import nangorblast.bomb.Bomb;
import nangorblast.bomb.Explosion;

public class GameRenderer {
    private Game game;

    public GameRenderer(Game game) {
        if (game == null) {
            throw new IllegalArgumentException("Game cannot be null");
        }
        this.game = game;
    }

    public void render() {
        if (game.getMap() == null || game.getPlayer() == null) {
            return;
        }
        clearScreen();
        renderMap();
        renderHUD();
    }

    public void renderMap() {
        if (game.getMap() == null || game.getPlayer() == null) {
            return;
        }
        Position playerPosition = game.getPlayer().getPosition();
        List<Position> enemyPositions = new ArrayList<>();
        Position bossPosition = null;
        if (game.getEnemies() != null) {
            for (Enemy enemy : game.getEnemies()) {
                if (enemy == null || !enemy.isAlive()) {
                    continue;
                }
                if (enemy instanceof BossEnemy) {
                    bossPosition = enemy.getPosition();
                } else {
                    enemyPositions.add(enemy.getPosition());
                }
            }
        }

        List<Position> bombPositions = new ArrayList<>();
        if (game.getBombs() != null) {
            for (Bomb bomb : game.getBombs()) {
                if (bomb != null && bomb.isActive()) {
                    bombPositions.add(bomb.getPosition());
                }
            }
        }
        List<Position> explosionPositions = new ArrayList<>();
        if (game.getExplosions() != null) {
            for (Explosion explosion : game.getExplosions()) {
                if (explosion != null && explosion.isActive()) {
                    explosionPositions.addAll(explosion.getArea());
                }
            }
        }
        renderMap(game.getMap(), playerPosition, enemyPositions, bossPosition, bombPositions, explosionPositions, game.getPowerUps());
    }

    public void renderMap(char[][] grid) {
        if (grid == null) {
            throw new IllegalArgumentException("Grid cannot be null");
        }
        for (char[] row : grid) {
            for (char tile : row) {
                System.out.print(tile);
                System.out.print(' ');
            }
            System.out.println();
        }
    }

    public void renderMap(GameMap map, Position playerPosition, List<Position> enemyPositions, Position bossPosition, List<Position> bombPositions, List<Position> explosionPositions, List<PowerUp> powerUps) {
        char[][] baseGrid = createBaseGrid(map);
        char[][] frame = buildFrame(baseGrid, playerPosition, enemyPositions, bossPosition, bombPositions, explosionPositions, powerUps);
        for (Enemy enemy : game.getEnemies()) {
            if (enemy instanceof Draco draco && draco.isAlive()) {
                addEntities(frame, draco.getWarningTiles(), '!');
                addEntities(frame, draco.getActiveAttackTiles(), '~');
            }
        }
        for (Bomb b : game.getBombs()) {
            if (!b.isActive()) {
                continue;
            }
            Position p = b.getPosition();
            if (map.inBounds(p) && frame[p.getY()][p.getX()] == 'o') {
                frame[p.getY()][p.getX()] = b.getSymbol();
            }
        }
        renderMap(frame);
    }

    public void renderHUD() {
        if (game == null || game.getPlayer() == null) {
            return;
        }
        renderHUD(game.getPlayer().getLives(), game.getScore(), game.getRemainingTime(), game.getPlayer().getActiveBombs(), game.getPlayer().getBombCapacity());
        System.out.println("Selected Bomb: " + game.getPlayer().getSelectedBomb().getDisplayName());
        renderDracoStatus();
    }

    public void renderHUD(int lives, int score, double remainingTime, int activeBombs, int bombCapacity) {
    System.out.println("================================");
    System.out.println("          NANGOR BLAST          ");
    System.out.println("================================");
    System.out.println("Lives       : " + lives);
    System.out.println("Score       : " + score);
    System.out.println("Time Left   : " + Math.max(0, (int) Math.ceil(remainingTime)) + "s");
    System.out.println("Bombs       : " + activeBombs + "/" + bombCapacity);
    System.out.println("================================");
    }

    public void clearScreen() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }
    
    private int getRenderPriority(char symbol) {
        switch (symbol) {
            case '*', '~':
                return 7;
            case 'P':
                return 6;
            case 'B', '!':
                return 5;
            case 'E':
                return 4;
            case 'o', 'O', '@':
                return 3;
            case '+', 'f', 's', 'r', 'h':
                return 2;
            default:
                return 1;
        }
    }
    
    private void placeSymbol(char[][] grid, int x, int y, char symbol) {
        if (grid == null || y < 0 || y >= grid.length) {
            return;
        }
        if (grid[y] == null || x < 0 || x >= grid[y].length) {
            return;
        }
        char current = grid[y][x];
        if (getRenderPriority(symbol) > getRenderPriority(current)) {
            grid[y][x] = symbol;
        }
    }

    private char[][] copyGrid(char[][] original) {
        if (original == null) {
            throw new IllegalArgumentException("Grid cannot be null");
        }
        char[][] copy = new char[original.length][];
        for (int y = 0; y < original.length; y++) {
            if (original[y] == null) {
                throw new IllegalArgumentException("Grid row cannot be null");
            }
            copy[y] = original[y].clone();
        }
        return copy;
    }

    private void addEntities(char[][] frame, List<Position> positions,char symbol) {
        if (positions == null) {
            return;
        }
        for (Position position : positions) {
            if (position != null) {
                placeSymbol(frame, position.getX(), position.getY(), symbol);
            }
        }
    }

    public char[][] buildFrame(char[][] baseGrid, Position playerPosition, List<Position> enemyPositions, Position bossPosition, List<Position> bombPositions, List<Position> explosionPositions, List<PowerUp> powerUps) {
        char[][] frame = copyGrid(baseGrid);
        addEntities(frame, enemyPositions, 'E');
        addEntities(frame, bombPositions, 'o');
        if (bossPosition != null) {
            placeSymbol(frame, bossPosition.getX(), bossPosition.getY(), 'B');
        }
        if (playerPosition != null) {
            placeSymbol(frame, playerPosition.getX(), playerPosition.getY(), 'P');
        }
        addEntities(frame, explosionPositions, '*');
        addPowerUps(frame, powerUps);
        return frame;
    }

    private char getPowerUpSymbol(PowerUpType type) {
        if (type == null) {
            throw new IllegalArgumentException("PowerUp type cannot be null");
        }
        switch (type) {
            case BOMB_UP:
                return '+';
            case FIRE_UP:
                return 'f';
            case SPEED_UP:
                return 's';
            case REMOTE_DETONATOR:
                return 'r';
            case HEART:
                return 'h';
            default:
                throw new IllegalArgumentException("Unknown PowerUp type: " + type);
        }
    }

    private void addPowerUp(char[][] frame, Position position, PowerUpType type) {
        if (position == null || type == null) {
            return;
        }
        placeSymbol(frame, position.getX(), position.getY(), getPowerUpSymbol(type));
    }


    private void addPowerUps(char[][] frame, List<PowerUp> powerUps) {
        if (powerUps == null) {
            return;
        }
        for (PowerUp powerUp : powerUps) {
            if (powerUp != null && powerUp.isActive()) {
                addPowerUp(frame, powerUp.getPosition(), powerUp.getType());
            }
        }
    }

    public char[][] createBaseGrid(GameMap map) {
        if (map == null) {
            throw new IllegalArgumentException("Map cannot be null");
        }
        int width = map.getWidth();
        int height = map.getHeight();
        char[][] grid = new char[height][width];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Position pos = new Position(x, y);
                Tile tile = map.getTile(pos);
                if (tile == null) {
                    grid[y][x] = ' ';
                    continue;
                }
                char symbol = tile.getSymbol();
                Block block = map.getBlockAt(pos);
                if (block != null && block.isActive()) {
                    symbol = block.getSymbol();
                }
                grid[y][x] = symbol;
            }
        }
        return grid;
    }

    private void renderDracoStatus() {
        for (Enemy enemy : game.getEnemies()) {
            if (!(enemy instanceof Draco draco)) {
                continue;
            }
            if (!draco.isAlive()) {
                System.out.println("Draco Status : Defeated!");
                return;
            }
            System.out.println("Draco HP     : " + draco.getHealth() + "/8 | Phase " + draco.getCurrentPhase());
            String status;
            if (draco.isVulnerable()) {
                status = "Draco is vulnerable!";
            } 
            else {
                String stage = draco.getAttackStage();
                AttackPattern pattern = draco.getAttackPattern();
                switch (stage) {
                    case "WARNING":
                        status = "Draco is preparing " + formatAttackName(pattern) + "!";
                        break;
                    case "ATTACKING":
                        status = "Draco is using " + formatAttackName(pattern) + "!";
                        break;
                    case "COOLDOWN":
                        status = "Draco is recovering!";
                        break;
                    default:
                        status = "Draco is preparing to attack!";
                        break;
                }
            }
            System.out.println("Draco Status : " + status);
            return;
        }
    }

    private String formatAttackName(AttackPattern pattern) {
        if (pattern == null) {
            return "an attack";
        }
        switch (pattern) {
            case FIRE_BREATH:
                return "Fire Breath";
            case BITE:
                return "Bite";
            case SWOOP:
                return "Swoop";
            case WING_GUST:
                return "Wing Gust";
            default:
                return "an attack";
        }
    }
}