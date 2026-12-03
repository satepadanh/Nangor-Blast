package nangorblast.bomb;
import java.util.Objects;
import nangorblast.player.Player;
import nangorblast.utils.Position;

public class RemoteBomb extends Bomb {
    public RemoteBomb(Position position, Player owner){
        super(position, BombType.REMOTE, owner, Objects.requireNonNull(owner, "owner tidak boleh null").getBlastRange(),
        Double.POSITIVE_INFINITY); //tidak pernah habis
    }

    //RemoteBomb nggak meledak sendiri, meledaknya lewat DETONATE atau kena ledakan lain
    @Override
    public boolean isReadyToExplode(){
        return false;
    }

    @Override
    public int getBossDamage(){
        return 1;
    }

}
