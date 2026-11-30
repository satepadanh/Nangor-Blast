package nangorblast.enemy;
import nangorblast.core.Game;
import nangorblast.utils.Position;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class PatrolMovement implements MovementBehavior {
    private final List<Position> patrolPath;
    private int currentIndex;

    public PatrolMovement(List<Position> patrolPath) {
        Objects.requireNonNull(patrolPath, "Patrol path cannot be null");
        if (patrolPath.isEmpty()) {
            throw new IllegalArgumentException("Patrol path cannot be empty");
        }
        this.patrolPath = new ArrayList<>(patrolPath);
        for (Position position : this.patrolPath) {
            Objects.requireNonNull(position, "Patrol position cannot be null");
        }
        this.currentIndex = 0;
    }

    public Position getNextPosition(NormalEnemy enemy, Game game) {
        Position nextPosition = patrolPath.get(currentIndex);
        currentIndex = (currentIndex + 1) % patrolPath.size();
        return nextPosition;
        //TODO: ntar ditambahin lagi kalo udah ada map nya 
    }
}
