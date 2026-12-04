package nangorblast.bomb;
import java.util.Objects;
import nangorblast.player.Player;
import nangorblast.utils.Position;

public class PumpedBomb extends Bomb {
    public static final double FUSE_TIME = 4.5;
    public static final int EXTRA_RANGE = 2;
    public static final int MAX_RANGE = 7;

    public PumpedBomb(Position position, Player owner){
        super(position, BombType.PUMPED, owner, Math.min(Objects.requireNonNull(owner, "owner tidak boleh null").getBlastRange()
         + EXTRA_RANGE, MAX_RANGE), FUSE_TIME);
    }

    @Override
    public int getBossDamage(){
        return 2;
    }
}
