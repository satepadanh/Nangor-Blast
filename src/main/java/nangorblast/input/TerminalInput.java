package nangorblast.input;

import java.io.IOException;
import java.io.UncheckedIOException;
import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import com.googlecode.lanterna.terminal.Terminal;

public final class TerminalInput {
    private TerminalInput() {
    }

    public static int pollKey(Terminal terminal) {
        try {
            KeyStroke key = terminal.pollInput();
            if (key == null) {
                return -1;
            }
            if (key.getKeyType() == KeyType.Escape) {
                return 27;
            }

            Character character = key.getCharacter();
            return character == null ? -1 : character;
        } catch (IOException e) {
            throw new UncheckedIOException("Gagal membaca tombol terminal", e);
        }
    }
}