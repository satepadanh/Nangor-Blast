package nangorblast.core;
import java.util.List;
import nangorblast.player.Player;
import nangorblast.map.GameMap;
import nangorblast.enemy.Enemy;
import nangorblast.bomb.Bomb;
import nangorblast.bomb.Explosion;
import nangorblast.powerups.PowerUp;
import nangorblast.utils.Direction;

public class Game {
    private Player player;
    private GameMap map;
    private List<Enemy> enemies;
    private List<Bomb> bomb;
    private List<Explosion> explosions;
    private List<PowerUp> powerUps;
    private int score;
    private double remainingTime;

}
