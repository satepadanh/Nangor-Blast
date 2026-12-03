import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Random;
import nangorblast.bomb.Bomb;
import nangorblast.bomb.BombType;
import nangorblast.core.Game;
import nangorblast.core.GameManager;
import nangorblast.core.GameState;
import nangorblast.map.MapLoader;
import nangorblast.powerups.PowerUpType;
import nangorblast.utils.Direction;
import nangorblast.utils.Position;

public class PlayerPowerUpSmoke {
    private static final String MAP = "config/greeen_garden.txt";

    private static final class ActiveBomb extends Bomb {
        ActiveBomb(Position tile) {
            position = tile;
            active = true;
        }
    }

    public static void main(String[] args) throws Exception {
        testRespawn();
        testRemoteAndRestart();
        testDrop();
    }

    private static void testRespawn() throws Exception {
        Game game = new Game(new MapLoader().loadFromFile(MAP), 4.0);
        var player = game.getPlayer();
        Position spawn = player.getPosition();
        game.getBombs().add(new ActiveBomb(spawn));
        player.applyPowerUp(PowerUpType.BOMB_UP);

        check(game.applyPlayerDamage(42), "First damage should be accepted");
        Position respawn = player.getPosition();
        check(!respawn.equals(spawn) && game.getMap().isWalkable(respawn), "Respawn should avoid the occupied spawn");
        check(Math.abs(respawn.getX() - spawn.getX()) + Math.abs(respawn.getY() - spawn.getY()) == 1,
                "Respawn should use a nearest free tile");
        check(player.getLives() == 2 && player.getBombCapacity() == 2, "One life lost, upgrade retained");
        game.updatePlayerTimers(1.25);
        check(player.isInvulnerable() && !game.applyPlayerDamage(43), "Respawn immunity before 1.5 seconds");
        game.updatePlayerTimers(0.25);
        check(!player.isInvulnerable() && !game.applyPlayerDamage(42) && player.getLives() == 2,
                "Immunity expires at 1.5 seconds and the same activation cannot damage again");
        System.out.println("PASS: blocked spawn, respawn immunity, duplicate damage, retained upgrade");
    }

    private static void testRemoteAndRestart() throws Exception {
        Game initial = new Game(new MapLoader().loadFromFile(MAP), 4.0);
        GameManager manager = new GameManager(initial);
        manager.selectBomb(BombType.REMOTE);
        check(initial.getPlayer().getSelectedBomb() == BombType.NORMAL, "Remote should start locked");
        manager.movePlayer(Direction.RIGHT);
        check(initial.getPlayer().getPosition().equals(new Position(2, 1)) && initial.getPowerUps().isEmpty(),
                "Moving right should collect the detonator");
        manager.selectBomb(BombType.REMOTE);
        check(initial.getPlayer().getSelectedBomb() == BombType.REMOTE, "Remote should unlock after pickup");

        manager.pauseGame();
        manager.restartGame();
        check(manager.getState() == GameState.PLAYING, "Restart should start a playing session");
        manager.selectBomb(BombType.REMOTE);
        String frame = render(manager);
        check(frame.contains("Selected bomb: NORMAL") && frame.contains("Pick up the Remote Detonator first."),
                "Restart should restore Normal and lock Remote");
        manager.movePlayer(Direction.RIGHT);
        manager.selectBomb(BombType.REMOTE);
        check(render(manager).contains("Selected bomb: REMOTE"), "Detonator should be collectible again after restart");
        System.out.println("PASS: guaranteed pickup, Remote unlock, restart reset");
    }

    private static void testDrop() throws Exception {
        Game game = new Game(new MapLoader().loadFromFile(MAP), 4.0);
        Position blockTile = new Position(4, 1);
        int powerUpsBefore = game.getPowerUps().size();
        Random guaranteedDrop = new Random(1) {
            @Override
            public double nextDouble() {
                return 0;
            }
        };
        check(game.hitBlock(blockTile, BombType.NORMAL, guaranteedDrop), "First hit should destroy the block");
        check(game.getMap().getBlockAt(blockTile) == null, "Destroyed block should be removed");
        check(game.getPowerUps().stream().anyMatch(item -> item.getPosition().equals(blockTile)),
                "Drop should appear on the block tile");
        check(!game.hitBlock(blockTile, BombType.NORMAL, guaranteedDrop)
                && game.getPowerUps().size() == powerUpsBefore + 1, "Second hit must not duplicate the drop");
        System.out.println("PASS: deterministic block drop, no duplicate on a second hit");
    }

    private static String render(GameManager manager) {
        PrintStream previous = System.out;
        var output = new ByteArrayOutputStream();
        try (var capture = new PrintStream(output)) {
            System.setOut(capture);
            manager.render();
        } finally {
            System.setOut(previous);
        }
        return output.toString();
    }

    private static void check(boolean result, String message) {
        if (!result) {
            throw new AssertionError(message);
        }
    }
}
