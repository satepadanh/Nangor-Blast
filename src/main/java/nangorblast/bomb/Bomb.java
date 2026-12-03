package nangorblast.bomb;
import nangorblast.utils.Position;
import nangorblast.player.Player;

public abstract class Bomb {
    protected Position position;
    protected BombType type;
    protected Player owner;
    protected int blastRange;
    protected double fuseTime;
    protected boolean active;

    public boolean occupies(Position tile) {
        return active && tile.equals(position);
    }

    public Position getPosition() {
        return position;
    }

    public BombType getType() {
        return type;
    }
}
