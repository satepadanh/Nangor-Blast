package nangorblast.core;

import nangorblast.bomb.BombType;
import nangorblast.utils.Direction;

public class GameManager {
    private Game currentGame;
    private GameLoop gameLoop;
    private GameState state = GameState.MENU;

    public GameManager() {
    }

    public GameManager(Game currentGame) {
        this.currentGame = currentGame;
        if (currentGame != null && currentGame.getPlayer() != null) {
            state = GameState.PLAYING;
        }
    }

    public void selectBomb(BombType type) {
        if (currentGame != null && currentGame.getPlayer() != null) {
            currentGame.getPlayer().selectBomb(type);
        }
    }

    public void movePlayer(Direction direction) {
        if (state == GameState.PLAYING && currentGame != null) {
            currentGame.movePlayer(direction);
        }
    }
}
