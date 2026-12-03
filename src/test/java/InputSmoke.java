import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import nangorblast.bomb.BombType;
import nangorblast.core.GameActions;
import nangorblast.core.GameState;
import nangorblast.input.InputHandler;
import nangorblast.player.Player;
import nangorblast.utils.Direction;
import nangorblast.utils.Position;

public class InputSmoke {
    private static final class TestGame implements GameActions {
        private final List<String> actions = new ArrayList<>();
        private Player player = new Player(new Position(1, 1), 4.0);
        private GameState state = GameState.MENU;

        public GameState getState() { return state; }
        public void startGame() { state = GameState.PLAYING; actions.add("start"); }
        public void showHowToPlay() { actions.add("help"); }
        public void exitGame() { actions.add("exit"); }
        public void invalidMenuInput() { actions.add("invalid"); }
        public void movePlayer(Direction direction) {
            player.moveTo(player.getPosition().move(direction), direction);
            actions.add(direction.name());
        }
        public void placeBomb() {
            if (player.tryReserveBombSlot()) actions.add("place");
        }
        public void selectBomb(BombType type) {
            actions.add(player.selectBomb(type) ? type.name() : "locked");
        }
        public void detonateRemoteBombs() { actions.add("detonate"); }
        public void pauseGame() { state = GameState.PAUSED; actions.add("pause"); }
        public void resumeGame() { state = GameState.PLAYING; actions.add("resume"); }
        public void restartGame() {
            player = new Player(new Position(1, 1), 4.0);
            state = GameState.PLAYING;
            actions.add("restart");
        }
        public void returnToMenu() { state = GameState.MENU; actions.add("menu"); }
    }

    public static void main(String[] args) {
        Queue<Integer> keys = new ArrayDeque<>();
        TestGame game = new TestGame();
        InputHandler handler = new InputHandler(() -> keys.isEmpty() ? -1 : keys.remove(), game);

        handler.readInput();
        handler.handleInput();
        for (char key : "x1WASD23BqpWpr".toCharArray()) {
            keys.add((int) key);
            handler.readInput();
            handler.handleInput();
        }

        List<String> expected = List.of("invalid", "start", "UP", "LEFT", "DOWN", "RIGHT",
                "PUMPED", "locked", "place", "detonate", "pause", "resume");
        if (!expected.equals(game.actions)) {
            throw new AssertionError("Unexpected actions: " + game.actions);
        }
        if (game.player.getSelectedBomb() != BombType.PUMPED || game.player.getActiveBombs() != 1) {
            throw new AssertionError("Bomb selection or placement was not applied");
        }
        for (char key : "prD".toCharArray()) {
            keys.add((int) key);
            handler.readInput();
            handler.handleInput();
        }
        if (!game.actions.subList(expected.size(), game.actions.size()).equals(List.of("pause", "restart", "RIGHT"))
                || !game.player.getPosition().equals(new Position(2, 1))
                || game.player.getSelectedBomb() != BombType.NORMAL || game.player.getActiveBombs() != 0) {
            throw new AssertionError("Restart did not dispatch subsequent input to the new player");
        }
        System.out.println("PASS: input, bomb selection, pause, and restart");
    }
}
