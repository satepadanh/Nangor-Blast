package nangorblast.enemy;
import nangorblast.core.Game;
import nangorblast.utils.Position;
import java.util.Objects;

public class ChaseMovement implements MovementBehavior {
    private static final int DETECTION_RANGE = 3;

    public boolean isWithinRange(Position enemyPosition, Position playerPosition) {
        Objects.requireNonNull(enemyPosition, "Enemy pposition cannot be null");
        Objects.requireNonNull(playerPosition, "Player position cannot be null");
        int distance = Math.abs(enemyPosition.getX() - playerPosition.getX()) + Math.abs(enemyPosition.getY() - playerPosition.getY());
        return distance <= DETECTION_RANGE;
    }

    @Override
    public Position getNextPosition(NormalEnemy enemy, Game game) {
        throw new UnsupportedOperationException("Chase movement not yet implemented");
    }
}
