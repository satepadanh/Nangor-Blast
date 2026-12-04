package nangorblast.bomb;
import nangorblast.utils.Position;
import nangorblast.player.Player;

public class PumpedBombFactory extends BombFactory {
    @Override
    public Bomb create(Position position, Player owner) {
        return new PumpedBomb(position, owner);
    }
}
