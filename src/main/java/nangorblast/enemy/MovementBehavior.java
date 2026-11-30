package nangorblast.enemy;
import nangorblast.core.Game;
import nangorblast.utils.Position;

public interface MovementBehavior {
    Position getNextPosition(NormalEnemy enemy, Game game);
}
