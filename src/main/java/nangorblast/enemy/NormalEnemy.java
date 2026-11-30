package nangorblast.enemy;
import nangorblast.utils.Position;

public class NormalEnemy extends Enemy {
    private MovementBehavior movementBehavior;
    
    public NormalEnemy(Position position, double speed, int scoreValue, MovementBehavior movementBehavior) {
        super(position, 1, speed, scoreValue);
        if (movementBehavior == null) {
            throw new IllegalArgumentException("Movement behavior cannot be null");
        }
        this.movementBehavior = movementBehavior;
    }

    @Override
    public void update(double dt) {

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
