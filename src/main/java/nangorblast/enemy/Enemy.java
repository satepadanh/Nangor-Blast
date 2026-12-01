package nangorblast.enemy;
import nangorblast.utils.Position;

public abstract class Enemy {
    protected Position position;
    protected int health;
    protected double speed;
    protected int scoreValue;
    protected boolean active;

    public Enemy(Position position, int health,  double speed, int scoreValue) {
        if (position == null) {
            throw new IllegalArgumentException("Position cannot be null");
        }
        if (health <= 0) {
            throw new IllegalArgumentException("Health must be higher than 0");
        }
        if (speed < 0) {
            throw new IllegalArgumentException("Speed must be positive");
        }
        this.position = position;
        this.health = health;
        this.speed = speed;
        this.scoreValue = scoreValue;
        this.active = true;
    }

    public boolean isAlive() {
        return active && health > 0;
    }

    public Position getPosition() {
        return position;
    }

    public int getHealth() {
        return health;
    }

    public double getSpeed() {
        return speed;
    }

    public int getScoreValue() {
        return scoreValue;
    }

    public abstract void update(double dt);

    public void takeDamage(int damage) {
        if (!isAlive() || damage <= 0) {
            return;
        }
        health = Math.max(0, health - damage);
        if (health == 0) {
            active = false;
        }
    }


}