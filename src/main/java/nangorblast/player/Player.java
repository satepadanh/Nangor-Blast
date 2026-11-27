package nangorblast.player;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import nangorblast.bomb.BombType;
import nangorblast.powerups.PowerUpType;
import nangorblast.utils.Direction;
import nangorblast.utils.Position;

public class Player {
    private static final int MAX_LIVES = 5;
    private static final int MAX_BOMB_CAPACITY = 3;
    private static final int MAX_BLAST_RANGE = 5;
    private static final double RESPAWN_INVULNERABILITY_SECONDS = 1.5;

    private Position position;
    private Direction direction;
    private int lives = 3;
    private int bombCapacity = 1;
    private int activeBombs;
    private int blastRange = 1;
    private final double baseSpeed;
    private double speed;
    private double invulnerabilityRemaining;
    private final Set<Long> damagingActivations = new HashSet<>();
    private boolean remoteUnlocked;
    private BombType selectedBomb = BombType.NORMAL;

    public Player(Position spawn, double baseSpeed) {
        if (!Double.isFinite(baseSpeed) || baseSpeed <= 0 || !Double.isFinite(2 * baseSpeed)) {
            throw new IllegalArgumentException("Base speed must be positive and have a finite upgrade limit");
        }
        this.position = Objects.requireNonNull(spawn, "spawn");
        this.direction = Direction.DOWN;
        this.baseSpeed = baseSpeed;
        this.speed = baseSpeed;
    }

    /** The game validates the destination and movement timing before calling this method. */
    public void moveTo(Position position, Direction direction) {
        Objects.requireNonNull(position, "position");
        Objects.requireNonNull(direction, "direction");
        this.position = position;
        this.direction = direction;
    }

    /** Each attack activation needs a unique ID shared by all its damage checks. */
    public boolean takeDamage(long activationId) {
        if (lives == 0 || isInvulnerable() || !damagingActivations.add(activationId)) {
            return false;
        }
        lives--;
        return true;
    }

    public void respawn(Position position) {
        if (lives > 0) {
            this.position = Objects.requireNonNull(position, "position");
            invulnerabilityRemaining = RESPAWN_INVULNERABILITY_SECONDS;
        }
    }

    /** Advances the invulnerability timer by elapsed playing time in seconds. */
    public void update(double dt) {
        if (!Double.isFinite(dt) || dt < 0) {
            throw new IllegalArgumentException("Elapsed time must be finite and nonnegative");
        }
        invulnerabilityRemaining = Math.max(0, invulnerabilityRemaining - dt);
    }

    public void applyPowerUp(PowerUpType type) {
        switch (type) {
            case BOMB_UP -> bombCapacity = Math.min(bombCapacity + 1, MAX_BOMB_CAPACITY);
            case FIRE_UP -> blastRange = Math.min(blastRange + 1, MAX_BLAST_RANGE);
            case SPEED_UP -> speed = Math.min(speed + 0.5 * baseSpeed, 2 * baseSpeed);
            case REMOTE_DETONATOR -> remoteUnlocked = true;
            case HEART -> {
                if (lives > 0) {
                    lives = Math.min(lives + 1, MAX_LIVES);
                }
            }
        }
    }

    public boolean selectBomb(BombType type) {
        Objects.requireNonNull(type, "type");
        if (type == BombType.REMOTE && !remoteUnlocked) {
            return false;
        }
        selectedBomb = type;
        return true;
    }

    /** Reserves one slot after the game validates the placement tile. */
    public boolean tryReserveBombSlot() {
        if (lives == 0 || activeBombs >= bombCapacity) {
            return false;
        }
        activeBombs++;
        return true;
    }

    /** Call once per completed bomb, or to undo a failed placement reservation. */
    public void releaseBombSlot() {
        if (activeBombs == 0) {
            throw new IllegalStateException("No active bomb slot to release");
        }
        activeBombs--;
    }

    public Position getPosition() {
        return position;
    }

    public Direction getDirection() {
        return direction;
    }

    public int getLives() {
        return lives;
    }

    public int getBombCapacity() {
        return bombCapacity;
    }

    public int getActiveBombs() {
        return activeBombs;
    }

    public int getBlastRange() {
        return blastRange;
    }

    public double getSpeed() {
        return speed;
    }

    public boolean isInvulnerable() {
        return invulnerabilityRemaining > 0;
    }

    public boolean isRemoteUnlocked() {
        return remoteUnlocked;
    }

    public BombType getSelectedBomb() {
        return selectedBomb;
    }
}
