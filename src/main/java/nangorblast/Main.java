package nangorblast;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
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
    
try (Terminal terminal = new DefaultTerminalFactory().setPreferTerminalEmulator(true).createTerminal()) {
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
    var reader = Executors.newSingleThreadScheduledExecutor();
    try {
      var inputTask = reader.scheduleWithFixedDelay(loop::readInput, 0, 8, TimeUnit.MILLISECONDS);
      long previous = System.nanoTime();
      long lastRender = previous - 100_000_000L;

      while (manager.isRunning()) {
        if (inputTask.isDone()) {
          try {
            inputTask.get();
          } catch (ExecutionException exception) {
            throw new IOException("Gagal membaca input terminal", exception.getCause());
          }
        }

        long now = System.nanoTime();
        double dt = (now - previous) / 1_000_000_000.0;
        previous = now;
        loop.tickQueuedInput(() -> manager.update(dt));
        if (!manager.isRunning()) {
          break;
        }
        if (now - lastRender >= 100_000_000L) {
            renderToTerminal(terminal, manager);
            lastRender = now;
        }
        Thread.sleep(16);
      }
    } finally {
      reader.shutdownNow();
      reader.awaitTermination(1, TimeUnit.SECONDS);
    }
  }

  public static GameLoop createGameLoop(Terminal terminal, GameActions gameActions) {
    InputHandler input = new InputHandler(() -> {
      synchronized (terminal) {
        return TerminalInput.pollKey(terminal);
      }
    }, gameActions);
    return new GameLoop(input, gameActions);
  }

  private static void renderToTerminal(
          Terminal terminal,
          GameManager manager) throws IOException {

      ByteArrayOutputStream buffer = new ByteArrayOutputStream();
      PrintStream originalOut = System.out;

      try (PrintStream capture = new PrintStream(
              buffer, true, StandardCharsets.UTF_8)) {

          System.setOut(capture);

          try {
              manager.render();
          } finally {
              System.setOut(originalOut);
          }
      }

      String output = buffer.toString(StandardCharsets.UTF_8);

      // Hilangkan ANSI clearScreen dari GameRenderer
      output = output.replace("\u001B[H\u001B[2J", "");

      synchronized (terminal) {
          terminal.clearScreen();
          terminal.setCursorPosition(0, 0);

          int x = 0;
          int y = 0;

          for (char c : output.toCharArray()) {
              if (c == '\n') {
                  x = 0;
                  y++;
              } else if (c != '\r') {
                  terminal.setCursorPosition(x, y);
                  terminal.putCharacter(c);
                  x++;
              }
          }

          terminal.flush();
      }
  }
}
