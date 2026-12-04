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
        try (var stream = GreenGardenSprites.class.getResourceAsStream("/green-garden/atlas.png")) {
            if (stream == null) {
                throw new IllegalStateException("Missing Green Garden sprite sheet");
            }
            BufferedImage atlas = ImageIO.read(stream);
            if (atlas == null || atlas.getWidth() != 1536 || atlas.getHeight() != 1024) {
                throw new IllegalStateException("Unexpected Green Garden sprite sheet dimensions");
            }
            var images = new HashMap<Character, BufferedImage>();
            images.put('.', tile(atlas, 33, 159, 276, 275, false));
            images.put('#', tile(atlas, 333, 159, 276, 275, false));
            images.put('D', tile(atlas, 632, 159, 274, 275, false));
            images.put('R', tile(atlas, 929, 159, 276, 275, false));
            images.put('X', tile(atlas, 1229, 159, 274, 275, false));
            images.put('P', tile(atlas, 194, 588, 232, 333, true));
            images.put('E', tile(atlas, 592, 627, 280, 292, true));
            images.put('B', tile(atlas, 1007, 540, 375, 384, true));
            return Map.copyOf(images);
        } catch (IOException exception) {
            throw new UncheckedIOException("Could not load Green Garden sprites", exception);
        }
    }

    private static BufferedImage tile(BufferedImage atlas, int x, int y, int width, int height, boolean actor) {
        var result = new BufferedImage(TILE_SIZE, TILE_SIZE, BufferedImage.TYPE_INT_ARGB);
        int drawWidth = TILE_SIZE;
        int drawHeight = TILE_SIZE;
        if (actor) {
            double scale = (TILE_SIZE - 2.0) / Math.max(width, height);
            drawWidth = (int) Math.round(width * scale);
            drawHeight = (int) Math.round(height * scale);
        }
        var graphics = result.createGraphics();
        try {
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            graphics.drawImage(atlas.getSubimage(x, y, width, height), (TILE_SIZE - drawWidth) / 2,
                    TILE_SIZE - drawHeight, drawWidth, drawHeight, null);
        } finally {
            graphics.dispose();
        }
        return result;
    }
}
