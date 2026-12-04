package nangorblast.core;

import nangorblast.bomb.BombType;
import nangorblast.map.InvalidMapException;
import nangorblast.map.MapLoader;
import nangorblast.ui.GameRenderer;
import nangorblast.ui.MenuRenderer;
import nangorblast.utils.Direction;

public class GameManager implements GameActions {
    private static final String MAP_PATH = "config/greeen_garden.txt";
    private static final double BASE_SPEED = 4.0;

    private final MapLoader mapLoader = new MapLoader();
    private final MenuRenderer menu = new MenuRenderer();
    private Game currentGame;
    private GameRenderer renderer;
    private GameState state = GameState.MENU;
    private boolean running = true;
    private boolean showingHelp;
    private String message = "";

    public GameManager() {
        
    }

    public GameManager(Game currentGame) {
        this.currentGame = currentGame;
        if (currentGame != null && currentGame.getPlayer() != null) {
            state = GameState.PLAYING;
            renderer = new GameRenderer(currentGame);
        }
    }

    @Override
    public GameState getState() {
        return state;
    }

    public boolean isRunning() {
        return running;
    }

    public Game getCurrentGame() {
        return currentGame;
    }

    @Override
    public boolean isShowingHelp() {
        return showingHelp;
    }

    public String getMessage() {
        return message;
    }

    @Override
    public void startGame() {
        if (state == GameState.MENU) {
            loadSession();
        }
    }

    @Override
    public void restartGame() {
        if (state == GameState.PAUSED) {
            loadSession();
        }
    }

    private void loadSession() {
        try {
            currentGame = new Game(mapLoader.loadFromFile(MAP_PATH), BASE_SPEED);
            renderer = new GameRenderer(currentGame);
            showingHelp = false;
            message = "";
            state = GameState.PLAYING;
        } catch (InvalidMapException exception) {
            message = exception.getMessage();
        }
    }

    @Override
    public void showHowToPlay() {
        showingHelp = true;
        message = "";
    }

    @Override
    public void exitGame() {
        running = false;
    }

    @Override
    public void invalidMenuInput() {
        message = "Choose 1, 2, or 3.";
    }

    @Override
    public void selectBomb(BombType type) {
        if (currentGame != null && currentGame.getPlayer() != null) {
            message = currentGame.getPlayer().selectBomb(type) ? "" : "Pick up the Remote Detonator first.";
        }
    }

    @Override
    public void movePlayer(Direction direction) {
        if (state == GameState.PLAYING && currentGame != null) {
            currentGame.movePlayer(direction);
        }
    }

    @Override
    public void placeBomb() {
        if (state != GameState.PLAYING || currentGame == null) {
            return;
        }
        message = currentGame.placeBomb()
            ? ""
            : "Cannot place bomb here or bomb capacity is full.";
    }

    @Override
    public void detonateRemoteBombs() {
        if (state != GameState.PLAYING || currentGame == null) {
            return;
        }
        message = currentGame.detonateRemoteBombs()
            ? ""
            : "No active Remote Bombs to detonate.";
    }

    @Override
    public void pauseGame() {
        if (state == GameState.PLAYING) {
            state = GameState.PAUSED;
            message = "";
        }
    }

    @Override
    public void resumeGame() {
        if (state == GameState.PAUSED) {
            state = GameState.PLAYING;
            message = "";
        }
    }

    @Override
    public void returnToMenu() {
        currentGame = null;
        renderer = null;
        state = GameState.MENU;
        showingHelp = false;
        message = "";
    }

    public void update(double dt) {
        if (state != GameState.PLAYING || currentGame == null) {
            return;
        }
        currentGame.update(dt);
        if (currentGame.getPlayer().getLives() <= 0
                || currentGame.getRemainingTime() <= 0) {
            state = GameState.LOSE;
            message = "";
            return;
        }
        if (currentGame.hasCompletedMap()) {
            currentGame.awardWinBonus();
            state = GameState.WIN;
            message = "";
        }
    }

    public void render() {
        switch (state) {
            case MENU -> {
                if (showingHelp) {
                    menu.showHowToPlay();
                } else {
                    menu.showMainMenu();
                }
                System.out.println();
            }
            case PLAYING -> renderer.render();
            case PAUSED -> menu.showPauseMenu();
            case WIN -> menu.showWinScreen(currentGame.getScore());
            case LOSE -> menu.showLoseScreen(currentGame.getScore());
        }
        if (!message.isEmpty()) {
            System.out.println(message);
        }
    }
}
