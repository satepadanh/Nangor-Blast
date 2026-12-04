package nangorblast.enemy;
import nangorblast.utils.Position;
import nangorblast.core.Game;

public class NormalEnemy extends Enemy {
    private MovementBehavior movementBehavior;
    private Game game;
    private double movementTimer = 0;
    
    public NormalEnemy(Position position, double speed, int scoreValue, MovementBehavior movementBehavior) {
        super(position, 1, speed, scoreValue);
        if (movementBehavior == null) {
            throw new IllegalArgumentException("Movement behavior cannot be null");
        }
        this.movementBehavior = movementBehavior;
    }

    @Override
    public void update(double dt) {
        if (!isAlive() || game == null || speed <= 0) {
            return;
        }
        if (!Double.isFinite(dt) || dt <= 0) {
            return;
        }
        movementTimer += dt;
        double moveInterval = 1.0 / speed;
        if (movementTimer < moveInterval) {
            return;
        }
        movementTimer %= moveInterval;
        Position next = movementBehavior.getNextPosition(this, game);
        if (next == null || next.equals(position)) {
            return;
        }
        int distance = Math.abs(next.getX() - position.getX()) + Math.abs(next.getY() - position.getY());
        if (distance != 1) {
            return;
        }
        if (!game.getMap().isWalkable(next)) {
            return;
        }
        for (Enemy other : game.getEnemies()) {
            if (other != this && other.isAlive() && next.equals(other.getPosition())) {
                return;
            }
        }
        for (nangorblast.bomb.Bomb bomb : game.getBombs()) {
            if (bomb != null && bomb.isActive() && bomb.occupies(next)) {
                return;
            }
        }
        if (game.getPlayer() != null && next.equals(game.getPlayer().getPosition())) {
            game.handleNormalEnemyContact();
            return;
        }
    position = next;
    }

    public void setGame(Game game) {
        if (game == null) {
            throw new IllegalArgumentException("Game cannot be null");
        }

        this.game = game;
    }

    public void setMovementBehavior(MovementBehavior movementBehavior) {
        if (movementBehavior == null) {
            throw new IllegalArgumentException("Movement behavior cannot be null");
        }
        this.movementBehavior = movementBehavior;
    }

    public MovementBehavior getMovementBehavior() {
        return movementBehavior;
    }
}
