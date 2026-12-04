package nangorblast.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GraphicsEnvironment;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayDeque;
import java.util.Queue;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.OverlayLayout;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.JLayeredPane;
import nangorblast.core.GameLoop;
import nangorblast.core.GameManager;
import nangorblast.core.GameState;
import nangorblast.input.InputHandler;
import nangorblast.core.Game;
import nangorblast.enemy.Draco;

public final class SwingGame {
    private static final int ESCAPE = 27;
    private static final Color BACKGROUND = new Color(0x132922);
    private static final Color SURFACE = new Color(0x24483C);
    private static final Color INK = new Color(0xF5F5DF);
    private static final Color ACCENT = new Color(0xCFF08A);

    private final GameManager manager = new GameManager();
    private final Queue<Integer> keys = new ArrayDeque<>();
    private final GameLoop loop = new GameLoop(new InputHandler(this::pollKey, manager), manager);
    private final JFrame window = new JFrame("Nangor Blast — Green Garden");
    private final CardLayout layout = new CardLayout();
    private final JPanel cards = new JPanel(layout);
    private final SwingBoard board = new SwingBoard();
    private final JLabel hud = label("", 15);
    private final JLabel status = label(" ", 14);
    private final JLabel outcome = label("", 32);
    private final JLabel finalScore = label("", 18);
    private final JPanel pause = pauseOverlay();
    private final Timer timer = new Timer(33, event -> tick());
    private long lastTick;
    private String currentCard;

    private SwingGame() {
        JPanel root = new JPanel(new BorderLayout(0, 8));
        root.setBackground(BACKGROUND);
        root.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        cards.add(menu(), "menu");
        cards.add(help(), "help");
        cards.add(game(), "game");
        cards.add(result(), "result");
        root.add(cards, BorderLayout.CENTER);
        status.setForeground(ACCENT);
        root.add(status, BorderLayout.SOUTH);
        window.setContentPane(root);
        installKeys(root);
        window.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        window.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent event) {
                timer.stop();
            }
        });
        window.pack();
        window.setMinimumSize(window.getSize());
        window.setLocationRelativeTo(null);
        refresh(0);
        window.setVisible(true);
        lastTick = System.nanoTime();
        timer.start();
    }

    public static void launch() {
        if (GraphicsEnvironment.isHeadless()) {
            System.err.println("GUI mode needs a desktop display. Run without --gui to use the terminal.");
            return;
        }
        SwingUtilities.invokeLater(SwingGame::new);
    }

    private JPanel menu() {
        JPanel title = stack();
        title.add(label("Nangor Blast", 38));
        title.add(label("GREEN GARDEN", 16));
        title.add(button("1  Start game", '1'));
        title.add(button("2  How to play", '2'));
        title.add(button("3  Exit", '3'));
        return centered(title);
    }

    private JPanel help() {
        JPanel text = stack();
        text.add(label("How to play", 30));
        text.add(label("Defeat the enemies and Draco, then reach the exit.", 16));
        text.add(label("WASD: move   •   B: place bomb   •   Q: detonate Remote", 15));
        text.add(label("1 / 2 / 3: Normal / Pumped / Remote   •   P or Esc: pause", 15));
        text.add(label("While paused: P or Esc to resume, R to restart, M for menu.", 15));
        text.add(button("Back to menu", ESCAPE));
        return centered(text);
    }

    private JLayeredPane game() {
        JPanel play = new JPanel(new BorderLayout(0, 8));
        play.setBackground(BACKGROUND);
        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.setBackground(SURFACE);
        top.setBorder(BorderFactory.createEmptyBorder(7, 8, 7, 8));
        top.add(hud, BorderLayout.CENTER);
        top.add(button("Pause", 'p'), BorderLayout.EAST);
        play.add(top, BorderLayout.NORTH);
        play.add(board, BorderLayout.CENTER);

        JPanel legend = stack();
        legend.add(label("Wood Breakable   Purple Reinforced   Gold Door Exit   Blue Cloak Player", 12));
        legend.add(legendRow(spriteLabel('o', "Normal"), spriteLabel('O', "Pumped"),
                spriteLabel('@', "Remote Bomb"), spriteLabel('*', "Blast"), label("! Danger", 12)));
        legend.add(legendRow(spriteLabel('+', "Bomb Up"), spriteLabel('f', "Fire Up"),
                spriteLabel('s', "Speed Up"), spriteLabel('r', "Detonator"), spriteLabel('h', "Heart")));
        play.add(legend, BorderLayout.SOUTH);

        JLayeredPane layers = new JLayeredPane() {
            @Override
            public void doLayout() {
                int width = getWidth();
                int height = getHeight();
                play.setBounds(0, 0, width, height);
                pause.setBounds(0, 0, width, height);
            }
        };
        layers.setPreferredSize(play.getPreferredSize());
        layers.add(play, JLayeredPane.DEFAULT_LAYER);
        layers.add(pause, JLayeredPane.PALETTE_LAYER);
        return layers;
    }

    private JPanel legendRow(JLabel... entries) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        row.setOpaque(false);
        for (JLabel entry : entries) {
            row.add(entry);
        }
        return row;
    }

    private JLabel spriteLabel(char symbol, String text) {
        JLabel entry = label(text, 12);
        Image icon = board.sprite(symbol).getScaledInstance(22, 22, Image.SCALE_REPLICATE);
        entry.setIcon(new ImageIcon(icon));
        return entry;
    }

    private JPanel pauseOverlay() {
        JPanel overlay = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                graphics.setColor(new Color(0, 0, 0, 190));
                graphics.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        overlay.setOpaque(false);
        JPanel box = stack();
        box.setBackground(SURFACE);
        box.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        box.add(label("Paused", 28));
        JPanel actions = new JPanel(new FlowLayout());
        actions.setOpaque(false);
        actions.add(button("Resume", 'p'));
        actions.add(button("Restart", 'r'));
        actions.add(button("Main menu", 'm'));
        box.add(actions);
        overlay.add(box);
        overlay.setVisible(false);
        return overlay;
    }

    private JPanel result() {
        JPanel panel = stack();
        panel.add(outcome);
        panel.add(finalScore);
        panel.add(button("Main menu", 'm'));
        return centered(panel);
    }

    private JPanel centered(JPanel contents) {
        JPanel container = new JPanel(new GridBagLayout());
        container.setBackground(BACKGROUND);
        container.add(contents);
        return container;
    }

    private JPanel stack() {
        JPanel panel = new JPanel(new java.awt.GridLayout(0, 1, 0, 8));
        panel.setBackground(BACKGROUND);
        return panel;
    }

    private JLabel label(String text, int size) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setForeground(INK);
        label.setFont(label.getFont().deriveFont(Font.BOLD, (float) size));
        return label;
    }

    private JButton button(String text, int key) {
        JButton button = new JButton(text);
        button.addActionListener(event -> keys.add(key));
        return button;
    }

    private void installKeys(JComponent root) {
        for (char key : "wasdbq123prm".toCharArray()) {
            bind(root, KeyEvent.getExtendedKeyCodeForChar(key), key);
        }
        bind(root, KeyEvent.VK_ESCAPE, ESCAPE);
    }

    private void bind(JComponent root, int keyCode, int key) {
        String name = "key-" + key;
        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(keyCode, 0), name);
        root.getActionMap().put(name, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                keys.add(key);
            }
        });
    }

    private int pollKey() {
        Integer key = keys.poll();
        return key == null ? -1 : key;
    }

    private void tick() {
        long now = System.nanoTime();
        double elapsed = (now - lastTick) / 1_000_000_000.0;
        lastTick = now;
        GameState before = manager.getState();
        loop.tick(() -> manager.update(elapsed));
        if (!manager.isRunning()) {
            timer.stop();
            window.dispose();
            return;
        }
        double animationTime = before == GameState.PLAYING && manager.getState() == GameState.PLAYING ? elapsed : 0;
        refresh(animationTime);
    }

    private void refresh(double elapsed) {
        GameState state = manager.getState();
        var game = manager.getCurrentGame();
        pause.setVisible(state == GameState.PAUSED);
        String card = switch (state) {
            case MENU -> manager.isShowingHelp() ? "help" : "menu";
            case PLAYING, PAUSED -> {
                var player = game.getPlayer();
                hud.setText("Lives " + player.getLives() + "     Score " + game.getScore()
                        + "     Time " + (int) Math.ceil(game.getRemainingTime()) + "s"
                        + "     Bombs " + player.getActiveBombs() + "/" + player.getBombCapacity()
                        + "     " + player.getSelectedBomb().getDisplayName());
                board.showGame(game, elapsed);
                yield "game";
            }
            case WIN, LOSE -> {
                outcome.setText(state == GameState.WIN ? "You win!" : "Game over");
                finalScore.setText("Final score: " + game.getScore());
                yield "result";
            }
        };
        if (!card.equals(currentCard)) {
            layout.show(cards, card);
            currentCard = card;
        }
        String feedback = manager.getMessage();
        if ((state == GameState.PLAYING || state == GameState.PAUSED) && game != null) {
            String dracoInfo = dracoStatus(game);
            status.setText(feedback.isEmpty()
                    ? dracoInfo
                    : feedback + " | " + dracoInfo);
        } 
        else {
            status.setText(feedback.isEmpty() ? " " : feedback);
        }
    }

    private String dracoStatus(Game game) {
        for (var enemy : game.getEnemies()) {
            if (!(enemy instanceof Draco draco)) {
                continue;
            }
            if (!draco.isAlive()) {
                return "Draco is defeated!";
            }
            String info = "Draco HP " + draco.getHealth() + "/8 | Phase " + draco.getCurrentPhase();
            if (draco.isVulnerable()) {
                return info + " | Draco is vulnerable!";
            }
            String attack = draco.getAttackPattern() == null
                    ? "an attack"
                    : switch (draco.getAttackPattern()) {
                        case FIRE_BREATH -> "Fire Breath";
                        case BITE -> "Bite";
                        case SWOOP -> "Swoop";
                        case WING_GUST -> "Wing Gust";
                    };
            String action = switch (draco.getAttackStage()) {
                case "WARNING" -> "Draco is preparing " + attack + "!";
                case "ATTACKING" -> "Draco is using " + attack + "!";
                case "COOLDOWN" -> "Draco is recovering!";
                default -> "Draco is ready!";
            };
            return info + " | " + action;
        }
        return "";
    }

}
