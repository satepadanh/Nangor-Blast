package nangorblast.player;
import nangorblast.utils.Position;
import nangorblast.utils.Direction;
import nangorblast.bomb.BombType;
import nangorblast.powerups.PowerUpType;

public class Player {
    private Position position;
    private Direction direction;
    private int lives;
    private int bombCapacity;
    private int activeBombs;
    private int blastRange;
    private double speed;
    private boolean invulnerable;
    private boolean remoteUnlocked;
    private BombType selectedBomb;
}
