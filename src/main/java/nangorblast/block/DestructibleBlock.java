package nangorblast.block;
import java.util.Optional;
import nangorblast.powerups.PowerUp;
import nangorblast.utils.Position;
import nangorblast.bomb.BombType;

public class DestructibleBlock extends Block {
    private final PowerUp hiddenPowerUp; 

    public DestructibleBlock(Position position) {
        this(position, null);
    }
    public DestructibleBlock(Position position, PowerUp hiddenPowerUp){
        super(position);
        this.hiddenPowerUp = hiddenPowerUp;
    }
    public Optional<PowerUp> getHiddenPowerUp(){
        return Optional.ofNullable(hiddenPowerUp);
    }
    @Override 
    public char getSymbol(){
        return 'D';
    }
    @Override 
    public boolean onHit(BombType type){
        if (!active) 
            return false;
        destroy();
        return true;
    }
}
