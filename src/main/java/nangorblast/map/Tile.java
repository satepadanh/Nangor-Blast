package nangorblast.map;
import nangorblast.utils.Position;
import nangorblast.block.Block;

public class Tile {
    public static final char FLOOR = '.';
    public static final char EXIT = 'X';
    private final Position position;
    private final char symbol; //Floor symbol = FLOOR or EXIT
    private Block block;//null if there is no block

    public Tile(Position position, char symbol){
        this(position, symbol, null);
    }

    public Tile(Position position, char symbol, Block block){
        this.position = position;
        this.symbol = symbol;
        this.block = block;
    }

    public Position getPosition(){
        return position;
    }
     public char getSymbol(){
        return symbol;
    }
     public boolean hasBlock(){
        return block != null;
    }

    public Block getBlock() {
        return block;
    }

     public boolean isExit(){
        return symbol == EXIT;
    }
     public boolean isWalkable(){
        return block == null;
    }

    //only GameMap can change the tiles.
    void setBlock (Block block){
        this.block = block;
    }
}
