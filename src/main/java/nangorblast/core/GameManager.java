package nangorblast.core;

import nangorblast.bomb.BombType;

public class GameManager {
    private Game currentGame;
    private GameLoop gameLoop;
    private GameState state;

    public GameManager() {
    }

    public GameManager(Game currentGame) {
        this.currentGame = currentGame;
    }

    public void selectBomb(BombType type) {
        if (currentGame != null && currentGame.getPlayer() != null) {
            currentGame.getPlayer().selectBomb(type);
        }
    }
}
