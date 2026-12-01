package nangorblast.block;
import nangorblast.utils.Position;
import nangorblast.bomb.BombType;

public abstract class Block {
    protected final Position position;
    protected boolean active = true;

    protected Block(Position position){
        if (position == null){
            throw new IllegalArgumentException("Position block tidak boleh null");
        }
        this.position = position;
    }

    public Position gePosition(){
        return position;
    }
    public boolean isActive(){
        return active;
    }

    //untuk print map
    public abstract char getSymbol();

    //dipanggil saat block kena Explosion; return true = block hancur
    public abstract boolean onHit(BombType type);
    protected void destroy(){
        active = false;
    }
}
