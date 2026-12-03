package nangorblast.core;

import nangorblast.bomb.BombType;
import nangorblast.utils.Direction;

public interface GameActions {
    GameState getState();

    void startGame();

    void showHowToPlay();

    default boolean isShowingHelp() {
        return false;
    }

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
