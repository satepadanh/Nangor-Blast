package nangorblast.block;
import nangorblast.utils.Position;
import nangorblast.bomb.BombType;

public class ReinforcedBlock extends Block {
    public ReinforcedBlock(Position position){
        super(position);
    }
    @Override 
    public char getSymbol(){
        return 'R';
    }
    @Override 
    public boolean onHit(BombType type){
        if (!active || type != BombType.PUMPED)
            return false;
        destroy();  //only when Pumped bomb can destroy it
        return true;
    }
}
