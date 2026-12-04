package nangorblast.core;

import java.util.Objects;
import nangorblast.input.InputHandler;

public class GameLoop {
    private final InputHandler input;
    private final GameActions gameActions;
    private boolean running;

    public GameLoop(InputHandler input, GameActions gameActions) {
        this.input = Objects.requireNonNull(input, "input");
        this.gameActions = Objects.requireNonNull(gameActions, "gameActions");
    }

    public void readInput() {
        input.readInput();
    }

    public void tick(Runnable updateGame) {
        readInput();
        tickQueuedInput(updateGame);
    }

    public void tickQueuedInput(Runnable updateGame) {
        GameState previousState = gameActions.getState();
        input.handleInput();
        if (previousState == GameState.PLAYING && gameActions.getState() == GameState.PLAYING) {
            updateGame.run();
        }
    }
}
