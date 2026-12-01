package nangorblast.ui;
import nangorblast.core.Game;
import java.util.List;
import nangorblast.utils.Position;
import nangorblast.powerups.PowerUpType;

public class GameRenderer {
    private Game game;

    public void render() {

    }

    public void renderMap() {
        // tunggu map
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

    public void renderHUD() {
        // tunggu bagian game dan player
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
        case '*':
            return 7;
        case 'P':
            return 6;
        case 'B':
            return 5;
        case 'E':
            return 4;
        case 'o':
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

    public char[][] buildFrame(char[][] baseGrid, int playerX, int playerY) {
        char[][] frame = copyGrid(baseGrid);
        placeSymbol(frame, playerX, playerY, 'P');
        return frame;
    }


    private void addEntities(char[][] frame, List<Position> positions,char symbol) {
        if (positions == null) {
            return;
        }
        for (Position position : positions) {
            if (position != null) {
                placeSymbol(
                    frame,
                    position.getX(),
                    position.getY(),
                    symbol
                );
            }
        }
    }

    public char[][] buildFrame(char[][] baseGrid, Position playerPosition, List<Position> enemyPositions, Position bossPosition, List<Position> bombPositions, List<Position> explosionPositions) {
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

}