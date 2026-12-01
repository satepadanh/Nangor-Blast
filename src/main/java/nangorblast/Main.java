package nangorblast;

import com.googlecode.lanterna.terminal.Terminal;
import nangorblast.core.GameActions;
import nangorblast.core.GameLoop;
import nangorblast.input.InputHandler;
import nangorblast.input.TerminalInput;

public class Main {
  public static void main(String[] args) {
    System.out.println("Welcome to Nangor Blast!");
  }

  public static GameLoop createGameLoop(Terminal terminal, GameActions gameActions) {
    InputHandler input = new InputHandler(() -> TerminalInput.pollKey(terminal), gameActions);
    return new GameLoop(input, gameActions);
  }
}
