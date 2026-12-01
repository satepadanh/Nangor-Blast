package nangorblast.map;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import nangorblast.block.Block;
import nangorblast.block.IndestructibleBlock;
import nangorblast.exception.InvalidMapException;
import nangorblast.utils.Direction;
import nangorblast.utils.Position;

public class MapValidator {
    public class MapValidator {
    public static final int WIDTH = 14;
    public static final int HEIGHT = 10;
    public static final int ENEMY_SPAWN_COUNT = 5;
    private static final String VALID_SYMBOLS = "#DR.PEBX";

    //validasi text layout mentah
 public void validateLayout(List<String> lines) throws InvalidMapException {
        if (lines.size() != HEIGHT) {
            throw new InvalidMapException(
                "Map harus memiliki " + HEIGHT + " baris, ditemukan " + lines.size());
        }
        int players = 0, enemies = 0, bosses = 0, exits = 0;

        for (int y = 0; y < lines.size(); y++) {
            String line = lines.get(y);
            if (line.length() != WIDTH) {
                throw new InvalidMapException("Baris " + (y + 1) + " harus memiliki "
                    + WIDTH + " kolom, ditemukan " + line.length());
            }
            for (int x = 0; x < line.length(); x++) {
                char c = line.charAt(x);
                if (VALID_SYMBOLS.indexOf(c) < 0) {
                    throw new InvalidMapException("Simbol tidak dikenal '" + c + "' pada "
                        + describe(new Position(x, y)));
                }
                switch (c) {
                    case 'P' -> players++;
                    case 'E' -> enemies++;
                    case 'B' -> bosses++;
                    case 'X' -> exits++;
                    default -> { }
                }
            }
        }
        requireCount("titik spawn Player (P)", players, 1);
        requireCount("titik spawn Normal Enemy (E)", enemies, ENEMY_SPAWN_COUNT);
        requireCount("titik spawn Boss (B)", bosses, 1);
        requireCount("pintu keluar (X)", exits, 1);
    }
}
//validasi gamemap 
public void validateMap(GameMap map) throws InvalidMapException {
        validateSpawns(map);
        validatePaths(map);
    }

    private void requireCount(String name, int actual, int expected) throws InvalidMapException {
        if (actual != expected) {
            throw new InvalidMapException("Map harus memiliki tepat " + expected + " "
                + name + ", ditemukan " + actual);
        }
    }

    private void validateSpawns(GameMap map) throws InvalidMapException {
        List<Position> points = new ArrayList<>();
        points.add(map.getPlayerSpawn());
        points.addAll(map.getEnemySpawns());
        points.add(map.getBossSpawn());
        points.add(map.getExitPosition());
          Set<Position> seen = new HashSet<>();
        for (Position p : points) {
            if (!map.isWalkable(p)) {
                throw new InvalidMapException("Titik spawn/exit berada pada tile yang tidak dapat dilalui: "
                    + describe(p));
            }
            if (!seen.add(p)) {
                throw new InvalidMapException("Dua titik spawn/exit menempati tile yang sama: "
                    + describe(p));
            }
        }
    }
     private void validatePaths(GameMap map) throws InvalidMapException {
        Set<Position> reachable = reachableFrom(map, map.getPlayerSpawn());
        if (!reachable.contains(map.getBossSpawn())) {
            throw new InvalidMapException("Area boss tidak dapat dijangkau dari titik spawn Player");
        }
        if (!reachable.contains(map.getExitPosition())) {
            throw new InvalidMapException("Pintu keluar tidak dapat dijangkau dari titik spawn Player");
        }
    
    private Set<Position> reachableFrom(GameMap map, Position start) {
        Set<Position> visited = new HashSet<>();
        Deque<Position> queue = new ArrayDeque<>();
        visited.add(start);
        queue.add(start);

        while (!queue.isEmpty()) {
            Position cur = queue.poll();
            for (Direction d : Direction.values()) {
                Position next = cur.move(d);
                if (map.inBounds(next) && !visited.contains(next) && isTraversable(map, next)) {
                    visited.add(next);
                    queue.add(next);
                }
            }
        }
        return visited;
    }

    private boolean isTraversable(GameMap map, Position p) {
        Block b = map.getBlockAt(p);
        return !(b instanceof IndestructibleBlock);
    }

     private String describe(Position p) {
        return "baris " + (p.getY() + 1) + ", kolom " + (p.getX() + 1);
    }
}
