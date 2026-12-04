package nangorblast.enemy;
import java.util.List;
import java.util.Objects;
import nangorblast.core.Game;
import nangorblast.utils.Position;

public class ChaseMovement implements MovementBehavior {
    private static final int DETECTION_RANGE = 3;
    private final PatrolMovement patrolMovement;

    public ChaseMovement(List<Position> patrolPath) {
        this.patrolMovement = new PatrolMovement(patrolPath);
    }

    public boolean isWithinRange(Position enemyPosition, Position playerPosition) {
        Objects.requireNonNull(enemyPosition, "Enemy position cannot be null");
        Objects.requireNonNull(playerPosition, "Player position cannot be null");
        int distance = Math.abs(enemyPosition.getX() - playerPosition.getX()) + Math.abs(enemyPosition.getY() - playerPosition.getY());
        return distance <= DETECTION_RANGE;
    }

    @Override
    public Position getNextPosition(NormalEnemy enemy, Game game) {
        Position current = enemy.getPosition();
        if (game == null || game.getMap() == null || game.getPlayer() == null) {
            return current;
        }
        Position playerPosition = game.getPlayer().getPosition();
        if (isWithinRange(current, playerPosition)) {
            return PatrolMovement.nextStepToward(enemy, game, playerPosition
            );
        }
        return patrolMovement.getNextPosition(enemy, game);
    }
}