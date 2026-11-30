package nangorblast.input;

import java.util.Objects;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.IntSupplier;
import nangorblast.bomb.BombType;
import nangorblast.core.GameState;
import nangorblast.utils.Direction;

public class InputHandler {
    private static final int ESCAPE = 27;
    private static final int MAX_KEYS_PER_TICK = 32;

    private final IntSupplier pollKey;
    private final GameActions game;
    private final Queue<Integer> pendingKeys = new ConcurrentLinkedQueue<>();

    /** pollKey returns one character, or -1 when the terminal has no key ready. */
    public InputHandler(IntSupplier pollKey, GameActions game) {
        this.pollKey = Objects.requireNonNull(pollKey, "pollKey");
        this.game = Objects.requireNonNull(game, "game");
    }

    /** Called by the terminal input reader. Game state is changed only by handleInput. */
    public void readInput() {
        int key = pollKey.getAsInt();
        if (key >= 0) {
            pendingKeys.add(Character.toLowerCase(key));
        }
    }

    /** Called by the game loop, including while the menu is open or the game is paused. */
    public void handleInput() {
        for (int count = 0; count < MAX_KEYS_PER_TICK; count++) {
            Integer key = pendingKeys.poll();
            if (key == null) {
                return;
            }
            GameState state = game.getState();
            switch (state) {
                case MENU -> handleMenuKey(key);
                case PLAYING -> handlePlayingKey(key);
                case PAUSED -> handlePausedKey(key);
                case WIN, LOSE -> {
                    if (key == 'm' || key == ESCAPE) {
                        game.returnToMenu();
                    }
                }
            }
            if (game.getState() != state || (state == GameState.PAUSED && key == 'r')) {
                pendingKeys.clear();
                return;
            }
        }
    }

    private void handleMenuKey(int key) {
        switch (key) {
            case '1' -> game.startGame();
            case '2' -> game.showHowToPlay();
            case '3' -> game.exitGame();
            default -> game.invalidMenuInput();
        }
    }

    private void handlePlayingKey(int key) {
        switch (key) {
            case 'w' -> game.movePlayer(Direction.UP);
            case 'a' -> game.movePlayer(Direction.LEFT);
            case 's' -> game.movePlayer(Direction.DOWN);
            case 'd' -> game.movePlayer(Direction.RIGHT);
            case 'b' -> game.placeBomb();
            case '1' -> game.selectBomb(BombType.NORMAL);
            case '2' -> game.selectBomb(BombType.PUMPED);
            case '3' -> game.selectBomb(BombType.REMOTE);
            case 'q' -> game.detonateRemoteBombs();
            case 'p', ESCAPE -> game.pauseGame();
            default -> { }
        }
    }

    private void handlePausedKey(int key) {
        switch (key) {
            case 'p', ESCAPE -> game.resumeGame();
            case 'r' -> game.restartGame();
            case 'm' -> game.returnToMenu();
            default -> { }
        }
    }

    /** Core implements these operations against the current session, including after restart. */
    public interface GameActions {
        GameState getState();

        void startGame();

        void showHowToPlay();

        void exitGame();

        void invalidMenuInput();

        void movePlayer(Direction direction);

        void placeBomb();

        void selectBomb(BombType type);

        void detonateRemoteBombs();

        void pauseGame();

        void resumeGame();

        void restartGame();

        void returnToMenu();
    }
}
