package nangorblast.map;
import java.util.List;
import nangorblast.block.Block;
import nangorblast.utils.Position;

public class GameMap {
    private Tile[][] tiles;
    private List<Block> blocks;
    private Position playerSpawn;
    private List<Position> enemySpawns;
    private Position bossSpawn;
    private Position exitPosition;

}
