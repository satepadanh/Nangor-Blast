package nangorblast.ui;

import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;

final class GreenGardenSprites {
    private static final int TILE_SIZE = 32;

    private GreenGardenSprites() {
    }

    static Map<Character, BufferedImage> load() {
        try {
            BufferedImage atlas = readAtlas("atlas.png");
            BufferedImage items = readAtlas("item-atlas.png");
            var images = new HashMap<Character, BufferedImage>();
            images.put('.', tile(atlas, 33, 159, 276, 275, false));
            images.put('#', tile(atlas, 333, 159, 276, 275, false));
            images.put('D', tile(atlas, 632, 159, 274, 275, false));
            images.put('R', tile(atlas, 929, 159, 276, 275, false));
            images.put('X', tile(atlas, 1229, 159, 274, 275, false));
            images.put('P', tile(atlas, 194, 588, 232, 333, true));
            images.put('E', tile(atlas, 592, 627, 280, 292, true));
            images.put('B', tile(atlas, 1007, 540, 375, 384, true));
            images.put('o', item(items, 274, 59, 180, 242, 22));
            images.put('O', item(items, 646, 30, 226, 286, 26));
            images.put('@', item(items, 1066, 55, 198, 255, 24));
            images.put('*', item(items, 217, 395, 262, 241, 32));
            images.put('+', item(items, 640, 401, 233, 230, 23));
            images.put('f', item(items, 1066, 388, 211, 242, 24));
            images.put('s', item(items, 236, 742, 261, 215, 25));
            images.put('h', item(items, 655, 758, 211, 192, 22));
            images.put('r', item(items, 1069, 701, 180, 260, 25));
            return Map.copyOf(images);
        } catch (IOException exception) {
            throw new UncheckedIOException("Could not load Green Garden sprites", exception);
        }
    }

    private static BufferedImage readAtlas(String name) throws IOException {
        try (var stream = GreenGardenSprites.class.getResourceAsStream("/green-garden/" + name)) {
            if (stream == null) {
                throw new IllegalStateException("Missing Green Garden sprite sheet: " + name);
            }
            BufferedImage atlas = ImageIO.read(stream);
            if (atlas == null || atlas.getWidth() != 1536 || atlas.getHeight() != 1024) {
                throw new IllegalStateException("Unexpected Green Garden sprite sheet dimensions: " + name);
            }
            return atlas;
        }
    }

    private static BufferedImage tile(BufferedImage atlas, int x, int y, int width, int height, boolean actor) {
        int drawWidth = TILE_SIZE;
        int drawHeight = TILE_SIZE;
        if (actor) {
            double scale = (TILE_SIZE - 2.0) / Math.max(width, height);
            drawWidth = (int) Math.round(width * scale);
            drawHeight = (int) Math.round(height * scale);
        }
        return drawTile(atlas.getSubimage(x, y, width, height), drawWidth, drawHeight, TILE_SIZE - drawHeight);
    }

    private static BufferedImage item(BufferedImage atlas, int x, int y, int width, int height, int size) {
        double scale = (double) size / Math.max(width, height);
        int drawWidth = (int) Math.round(width * scale);
        int drawHeight = (int) Math.round(height * scale);
        return drawTile(atlas.getSubimage(x, y, width, height), drawWidth, drawHeight, (TILE_SIZE - drawHeight) / 2);
    }

    private static BufferedImage drawTile(BufferedImage sprite, int width, int height, int y) {
        var result = new BufferedImage(TILE_SIZE, TILE_SIZE, BufferedImage.TYPE_INT_ARGB);
        var graphics = result.createGraphics();
        try {
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            graphics.drawImage(sprite, (TILE_SIZE - width) / 2, y, width, height, null);
        } finally {
            graphics.dispose();
        }
        return result;
    }
}
