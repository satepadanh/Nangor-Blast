package nangorblast.block;
import nangorblast.utils.Position;
import nangorblast.bomb.BombType;

public class IndestructibleBlock extends Block {
    public IndestructibleBlock(Position position){
        super(position);
    }

    @Override 
    public char getSymbol(){
        return '#';
    }
    @Override 
    public boolean onHit(BombType type){
        return false;
    }
}
