package nangorblast;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Arrays;
import com.googlecode.lanterna.terminal.DefaultTerminalFactory;
import com.googlecode.lanterna.terminal.Terminal;
import nangorblast.core.GameActions;
import nangorblast.core.GameLoop;
import nangorblast.core.GameManager;
import nangorblast.input.InputHandler;
import nangorblast.input.TerminalInput;
import nangorblast.ui.SwingGame;

public class Main {
  public static void main(String[] args) {
    if (Arrays.asList(args).contains("--gui")) {
      SwingGame.launch();
      return;
    }
    GameManager manager = new GameManager();
    try (Terminal terminal = new DefaultTerminalFactory().setForceTextTerminal(true).createTerminal()) {
      terminal.enterPrivateMode();
      terminal.setCursorVisible(false);
      run(terminal, manager);
    } catch (IOException | UncheckedIOException exception) {
      System.err.println("Terminal error: " + exception.getMessage());
    } catch (InterruptedException exception) {
      Thread.currentThread().interrupt();
    }
  }

  private static void run(Terminal terminal, GameManager manager) throws IOException, InterruptedException {
    GameLoop loop = createGameLoop(terminal, manager);
    long previous = System.nanoTime();
    long lastRender = previous - 100_000_000L;

    while (manager.isRunning()) {
      long now = System.nanoTime();
      double dt = (now - previous) / 1_000_000_000.0;
      previous = now;
      loop.tick(() -> manager.update(dt));
      if (!manager.isRunning()) {
        break;
      }
      if (now - lastRender >= 100_000_000L) {
        terminal.clearScreen();
        terminal.setCursorPosition(0, 0);
        terminal.flush();
        manager.render();
        System.out.flush();
        lastRender = now;
      }
      Thread.sleep(16);
    }
  }

  public static GameLoop createGameLoop(Terminal terminal, GameActions gameActions) {
    InputHandler input = new InputHandler(() -> TerminalInput.pollKey(terminal), gameActions);
    return new GameLoop(input, gameActions);
  }
}
