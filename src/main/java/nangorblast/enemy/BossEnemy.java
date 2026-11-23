package nangorblast.enemy;
import nangorblast.utils.Direction;

public abstract class BossEnemy extends Enemy {
    protected int maxHealth;
    protected int currentPhase;
    protected Direction direction;
    protected AttackPattern attackPattern;
    protected double attackCooldown;
    protected boolean vulnerable;

}
