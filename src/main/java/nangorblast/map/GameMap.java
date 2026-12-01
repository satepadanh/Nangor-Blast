package nangorblast.map;
import java.util.ArrayList;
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

    public GameMap(Tile[][] tiles, Position playerSpawn, List<Position> enemySpawns, Position bossSpawn, Position exitPosition){
        this.tiles = tiles;
        this.playerSpawn = playerSpawn;
        this.enemySpawns = List.copyOf(enemySpawns);
        this.bossSpawn = bossSpawn;
        this.exitPosition = exitPosition;

        //ambil semua blocks dari tiles, jadi blocks konsisten terus
        this.blocks = new ArrayList<>();
        for (Tile[] row : tiles){
            for (Tile t : row){
                if (t.hasBlock()) blocks.add(t.getBlock());
            }
        }
    }

    public int getWidth(){
        return tiles[0].length;
    }
    public int getHeight(){
        return tiles.length;
    }

    public boolean inBounds(Position p){
        return p.getX() >= 0 && p.getX() < getWidth() && p.getY() >= 0 && p.getY() < getHeight();
    }

    public Tile getTile(Position p){
        if (!inBounds(p)){
            throw new IllegalArgumentException("Posisi di luar map: " + p);
        }
        return tiles[p.getY()][p.getX()];
    }

    //block dalam posisi p atau null
    public Block getBlockAt(Position p) {
        return inBounds(p) ? tiles[p.getY()][p.getX()].getBlock() : null;
    }

    //bisa dilewati kalau di dalam map dan tilenya kosong (bom dicek terpisah)
    public boolean isWalkable(Position p) {
        return inBounds(p) && !tiles[p.getY()][p.getX()].hasBlock();
    }

    //Menghapus blok dari map (bagian ini dipanggil habis blocknya hancur)
    public boolean removeBlock(Position p) {
        Block b = getBlockAt(p);
        if (b == null) return false;
        tiles[p.getY()][p.getX()].setBlock(null);
        blocks.remove(b);
        return true;
    }

    //salinan daftar blok, aman diiterasi walau blok dihapus saat iterasi
    public List<Block> getBlocks() { 
        return List.copyOf(blocks); 
    }

    public Position getPlayerSpawn(){
         return playerSpawn;
         }
    public List<Position> getEnemySpawns(){
         return enemySpawns; 
        }
    public Position getBossSpawn(){
         return bossSpawn;
         }
    public Position getExitPosition(){
         return exitPosition;
         }
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int y = 0; y < getHeight(); y++) {
            for (int x = 0; x < getWidth(); x++) {
                Position p = new Position(x, y);
                Tile t = tiles[y][x];
                char c = t.getSymbol();
                if (t.hasBlock()) 
                    c = t.getBlock().getSymbol();
                else if (p.equals(playerSpawn))   
                    c = 'P';
                else if (enemySpawns.contains(p)) 
                    c = 'E';
                else if (p.equals(bossSpawn))     
                    c = 'B';
                sb.append(c);
            }
            sb.append('\n');
        }
        return sb.toString();
    }
}
