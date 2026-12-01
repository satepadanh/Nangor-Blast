package nangorblast.map;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import nangorblast.block.Block;
import nangorblast.block.DestructibleBlock;
import nangorblast.block.IndestructibleBlock;
import nangorblast.block.ReinforcedBlock;
import nangorblast.exception.InvalidMapException;
import nangorblast.utils.Position;

public class MapLoader {
   public class MapLoader {
    private final MapValidator validator;

    public MapLoader() { this(new MapValidator()); }

    public MapLoader(MapValidator validator) { this.validator = validator; }

    public GameMap loadFromFile(String path) throws InvalidMapException {
        try {
            return loadFromLines(Files.readAllLines(Path.of(path)));
        } catch (IOException e) {
            throw new InvalidMapException("Gagal membaca file map '" + path + "': " + e.getMessage(), e);
        }
    }
}
 public GameMap loadFromLines(List<String> rawLines) throws InvalidMapException {
        List<String> lines = rawLines.stream()
                .map(String::stripTrailing)
                .filter(l -> !l.isBlank())
                .toList();

        validator.validateLayout(lines);  
        int height = lines.size();
        int width = lines.get(0).length();
        Tile[][] tiles = new Tile[height][width];

        Position playerSpawn = null, bossSpawn = null, exitPosition = null;
        List<Position> enemySpawns = new ArrayList<>();

         for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                char c = lines.get(y).charAt(x);
                Position pos = new Position(x, y);
                Block block = null;
                char terrain = Tile.FLOOR;

                switch (c) {
                    case '#' -> block = new IndestructibleBlock(pos);
                    case 'D' -> block = new DestructibleBlock(pos);  
                    case 'R' -> block = new ReinforcedBlock(pos);
                    case 'P' -> playerSpawn = pos;
                    case 'E' -> enemySpawns.add(pos);
                    case 'B' -> bossSpawn = pos;
                    case 'X' -> { exitPosition = pos; terrain = Tile.EXIT; }
                    default  -> { }   // '.'
                }
                tiles[y][x] = new Tile(pos, terrain, block);
            }
        }

        GameMap map = new GameMap(tiles, playerSpawn, enemySpawns, bossSpawn, exitPosition);
        validator.validateMap(map);
        return map;
    }
}
