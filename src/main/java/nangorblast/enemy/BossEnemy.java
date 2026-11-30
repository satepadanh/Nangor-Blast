package nangorblast.enemy;
import nangorblast.utils.Direction;
import nangorblast.utils.Position;

public abstract class BossEnemy extends Enemy {
    protected int maxHealth;
    protected int currentPhase;
    protected Direction direction;
    protected AttackPattern attackPattern;
    protected double attackCooldown;
    protected boolean vulnerable;

    public BossEnemy(Position position, double speed, int scoreValue) {
        super(position, 8, speed, scoreValue);
        this.maxHealth = 8;
        this.currentPhase = 1;
        this.direction = Direction.DOWN;
        this.attackPattern = null;
        this.attackCooldown = 0;
        this.vulnerable = false;
    }

    public void chooseAttack() {

    }

    public void performAttack() {

    }

    @Override
    public void update(double dt) {

    }

    @Override 
    public void takeDamage(int damage) {
        if (!vulnerable || !isAlive()) {
            return;
        }
        super.takeDamage(damage);
        if (health <= maxHealth /2) {
            currentPhase = 2;
        }
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public int getCurrentPhase() {
        return currentPhase;
    }

    public boolean isVulnerable() {
        return vulnerable;
    }

    public AttackPattern getAttackPattern() {
        return attackPattern;
    }
}