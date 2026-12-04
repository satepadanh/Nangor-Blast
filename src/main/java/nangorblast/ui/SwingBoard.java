package nangorblast.ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JPanel;
import nangorblast.bomb.BombType;
import nangorblast.core.Game;
import nangorblast.enemy.BossEnemy;
import nangorblast.enemy.Draco;
import nangorblast.enemy.Enemy;
import nangorblast.utils.Position;

final class SwingBoard extends JPanel {
    private static final Color FLOOR = new Color(0x26483D);
    private static final double STEP_SECONDS = 0.14;
    private final Map<Character, BufferedImage> sprites = GreenGardenSprites.load();
    private Map<Object, Motion> actors = new IdentityHashMap<>();
    private char[][] frame;
    private Game renderedGame;
    private GameRenderer renderer;
    private int lastLives;
    private boolean playerFacesLeft;

    SwingBoard() {
        setBackground(new Color(0x132922));
        setPreferredSize(new Dimension(616, 440));
    }

    BufferedImage sprite(char symbol) {
        return sprites.get(symbol);
    }

    void showGame(Game game, double elapsed) {
        if (game != renderedGame) {
            renderedGame = game;
            renderer = new GameRenderer(game);
            actors.clear();
            playerFacesLeft = false;
        }

        var player = game.getPlayer();
        switch (player.getDirection()) {
            case LEFT -> playerFacesLeft = true;
            case RIGHT -> playerFacesLeft = false;
            case UP, DOWN -> { }
        }
        if (lastLives > player.getLives()) {
            actors.remove(player);
        }
        lastLives = player.getLives();
        var nextActors = new IdentityHashMap<Object, Motion>();
        if (player.getLives() > 0) {
            nextActors.put(player, motion(player, 'P', player.getPosition(), elapsed));
        }
        for (Enemy enemy : game.getEnemies()) {
            if (enemy.isAlive()) {
                char symbol = enemy instanceof BossEnemy ? 'B' : 'E';
                nextActors.put(enemy, motion(enemy, symbol, enemy.getPosition(), elapsed));
            }
        }
        actors = nextActors;

        List<Position> explosionPositions = game.getExplosions().stream()
                .filter(explosion -> explosion.isActive())
                .flatMap(explosion -> explosion.getArea().stream())
                .toList();
        frame = renderer.buildFrame(renderer.createBaseGrid(game.getMap()), null, List.of(), null,
                List.of(), explosionPositions, game.getPowerUps());
        for (var bomb : game.getBombs()) {
            Position position = bomb.getPosition();
            BombType type = bomb.getType();
            if (position != null && type != null && bomb.occupies(position) && game.getMap().inBounds(position)) {
                int x = position.getX();
                int y = position.getY();
                if ("*!".indexOf(frame[y][x]) < 0) {
                    frame[y][x] = switch (type) {
                        case NORMAL -> 'o';
                        case PUMPED -> 'O';
                        case REMOTE -> '@';
                    };
                }
            }
        }
        for (Enemy enemy : game.getEnemies()) {
            if (!(enemy instanceof Draco draco) || !draco.isAlive()) {
                continue;
            }
            for (Position p : draco.getWarningTiles()) {
                if (game.getMap().inBounds(p)) {
                    int x = p.getX();
                    int y = p.getY();
                    if (frame[y][x] != '*') {
                        frame[y][x] = '!';
                    }
                }
            }
            for (Position p : draco.getActiveAttackTiles()) {
                if (game.getMap().inBounds(p)) {
                    int x = p.getX();
                    int y = p.getY();
                    if (frame[y][x] != '*') {
                        frame[y][x] = '~';
                    }
                }
            }
        }
        repaint();
    }

    private Motion motion(Object actor, char symbol, Position target, double elapsed) {
        Motion previous = actors.get(actor);
        if (previous == null) {
            return new Motion(symbol, target, target, STEP_SECONDS);
        }
        if (previous.target.equals(target)) {
            return new Motion(symbol, previous.from, target, Math.min(STEP_SECONDS, previous.elapsed + elapsed));
        }
        int distance = Math.abs(previous.target.getX() - target.getX())
                + Math.abs(previous.target.getY() - target.getY());
        return distance == 1
                ? new Motion(symbol, previous.target, target, 0)
                : new Motion(symbol, target, target, STEP_SECONDS);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        if (frame == null) {
            return;
        }
        int columns = frame[0].length;
        int rows = frame.length;
        int size = Math.min(getWidth() / columns, getHeight() / rows);
        if (size < 2) {
            return;
        }
        int left = (getWidth() - columns * size) / 2;
        int top = (getHeight() - rows * size) / 2;
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, Math.max(10, size / 3)));
        for (int y = 0; y < rows; y++) {
            for (int x = 0; x < columns; x++) {
                int pixelX = left + x * size;
                int pixelY = top + y * size;
                char symbol = frame[y][x];
                BufferedImage tile = sprite(symbol);
                boolean terrain = ".#DRX".indexOf(symbol) >= 0;
                if (!terrain) {
                    g.drawImage(sprite('.'), pixelX, pixelY, size, size, null);
                }
                if (tile == null) {
                    drawMarker(g, symbol, pixelX, pixelY, size);
                } else {
                    g.drawImage(tile, pixelX, pixelY, size, size, null);
                }
            }
        }
        g.clipRect(left, top, columns * size, rows * size);
        for (Motion actor : actors.values()) {
            drawActor(g, actor, left, top, size);
        }
        g.dispose();
    }

    private void drawActor(Graphics2D g, Motion actor, int left, int top, int size) {
        double progress = actor.elapsed / STEP_SECONDS;
        double x = actor.from.getX() + (actor.target.getX() - actor.from.getX()) * progress;
        double y = actor.from.getY() + (actor.target.getY() - actor.from.getY()) * progress;
        double stepLift = Math.sin(progress * Math.PI) * size * 0.045;
        int pixelX = left + (int) Math.round(x * size);
        int pixelY = top + (int) Math.round(y * size - stepLift);
        BufferedImage sprite = sprites.get(actor.symbol);
        if (actor.symbol == 'P' && playerFacesLeft) {
            g.drawImage(sprite, pixelX + size, pixelY, -size, size, null);
        } else {
            g.drawImage(sprite, pixelX, pixelY, size, size, null);
        }
    }

    private static void drawMarker(Graphics2D g, char symbol, int x, int y, int size) {
        Marker marker = Marker.from(symbol);
        int inset = Math.max(1, size / 7);
        g.setColor(marker.color);
        g.fillRoundRect(x + inset, y + inset, size - inset * 2, size - inset * 2, 6, 6);
        if (!marker.label.isEmpty()) {
            var metrics = g.getFontMetrics();
            g.setColor(marker.ink);
            g.drawString(marker.label, x + (size - metrics.stringWidth(marker.label)) / 2,
                    y + (size - metrics.getHeight()) / 2 + metrics.getAscent());
        }
    }

    private record Motion(char symbol, Position from, Position target, double elapsed) {
    }

    private record Marker(Color color, Color ink, String label) {
        private static final Color DARK = new Color(0x17261F);
        static Marker from(char tile) {
            return switch (tile) {
                case '!' -> new Marker(
                        new Color(0xF6DC62), DARK, "!");
                case '~' -> new Marker(
                        new Color(0xE75D5D), DARK, "!");
                default -> new Marker(FLOOR, DARK, "");
            };
        }
    }
}
