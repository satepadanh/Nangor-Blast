package nangorblast.bomb;
import java.util.Objects;
import nangorblast.player.Player;
import nangorblast.utils.Position;

public class NormalBomb extends Bomb {
    public static final double FUSE_TIME = 3.0;
    public NormalBomb(Position position, Player owner){
        super(position, BombType.NORMAL, owner, Objects.requireNonNull(owner, "owner tidak boleh null").getBlastRange(), FUSE_TIME);
    }
    @Override
    public int getBossDamage(){
        return 1;
    }
}
