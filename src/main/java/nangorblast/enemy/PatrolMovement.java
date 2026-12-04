package nangorblast.enemy;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Queue;
import nangorblast.bomb.Bomb;
import nangorblast.core.Game;
import nangorblast.utils.Direction;
import nangorblast.utils.Position;

public class PatrolMovement implements MovementBehavior {
    private final List<Position> patrolPath;
    private int currentIndex;

    public PatrolMovement(List<Position> patrolPath) {
        Objects.requireNonNull(patrolPath, "Patrol path cannot be null");
        if (patrolPath.isEmpty()) {
            throw new IllegalArgumentException("Patrol path cannot be empty");
        }
        this.patrolPath = new ArrayList<>(patrolPath);
        for (Position p : patrolPath) {
            Objects.requireNonNull(p, "Patrol position cannot be null");
        }
        this.currentIndex = 0;
    }

    @Override
    public Position getNextPosition(NormalEnemy enemy, Game game) {
        Position current = enemy.getPosition();
        if (game == null || game.getMap() == null) {
            return current;
        }
        if (patrolPath.size() == 1) {
            return current;
        }
        Position target = patrolPath.get(currentIndex);
        if (current.equals(target)) {
            currentIndex = (currentIndex + 1) % patrolPath.size();
            target = patrolPath.get(currentIndex);
        }
        return nextStepToward(enemy, game, target);
    }

    static Position nextStepToward(NormalEnemy enemy, Game game, Position target) {
        Position start = enemy.getPosition();
        if (game == null || game.getMap() == null
                || target == null || start.equals(target)) {
            return start;
        }
        Queue<Position> queue = new ArrayDeque<>();
        Map<Position, Position> previous = new HashMap<>();
        queue.add(start);
        previous.put(start, null);
        while (!queue.isEmpty()) {
            Position current = queue.poll();
            if (current.equals(target)) {
                break;
            }
            for (Direction direction : Direction.values()) {
                Position next = current.move(direction);
                if (previous.containsKey(next)) {
                    continue;
                }
                if (!canTraverse(next, enemy, game, target)) {
                    continue;
                }
                previous.put(next, current);
                queue.add(next);
            }
        }
        if (!previous.containsKey(target)) {
            return start;
        }
        Position step = target;
        while (!start.equals(previous.get(step))) {
            step = previous.get(step);
        }
        return step;
    }

    private static boolean canTraverse(
            Position pos, NormalEnemy enemy,
            Game game, Position target) {
        if (!game.getMap().isWalkable(pos)) {
            return false;
        }
        for (Enemy other : game.getEnemies()) {
            if (other != null && other != enemy && other.isAlive() && pos.equals(other.getPosition())) {
                return false;
            }
        }
        for (Bomb bomb : game.getBombs()) {
            if (bomb != null && bomb.isActive() && bomb.occupies(pos)) {
                return false;
            }
        }
        return true;
    }
}
