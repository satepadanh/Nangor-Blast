package nangorblast.bomb;
import nangorblast.utils.Position;
import nangorblast.player.Player;

public abstract class BombFactory {
    public abstract Bomb create(Position position, Player owner);

    //Milih factory sesuai bomb yang dipilih player
    public static BombFactory of(BombType type){
        return switch (type){
            case NORMAL -> new NormalBombFactory();
            case PUMPED -> new PumpedBombFactory();
            case REMOTE -> new RemoteBombFactory();
        };
    }
}
