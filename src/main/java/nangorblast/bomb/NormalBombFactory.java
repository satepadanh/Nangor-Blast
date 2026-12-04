package nangorblast.bomb;
import nangorblast.utils.Position;
import nangorblast.player.Player;

public class NormalBombFactory extends BombFactory {
    @Override
    public Bomb create(Position position, Player owner) {
        return new NormalBomb(position, owner);
    }
}
