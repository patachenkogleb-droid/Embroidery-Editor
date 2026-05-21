import javafx.scene.paint.Color;

public class EmbroideryModel {

    public static final Color EMPTY = Color.TRANSPARENT;

    private final int width;
    private final int height;
    private final Color[][] grid;

    public EmbroideryModel(int width, int height) {
        this.width = width;
        this.height = height;
        this.grid = new Color[height][width];
        clear();
    }

    public void setStitch(int x, int y, Color color) {
        if (x >= 0 && x < width && y >= 0 && y < height) {
            grid[y][x] = color;
        }
    }

    public Color getStitch(int x, int y) {
        if (x >= 0 && x < width && y >= 0 && y < height) {
            return grid[y][x];
        }
        return EMPTY;
    }

    public void clear() {
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                grid[y][x] = EMPTY;
            }
        }
    }

    public void symmetryLeftToRight() {

    }

    public void applyVerticalSymmetry() {
    }

    public void duplicatePattern(int startX, int startY, int endX, int endY, int targetX, int targetY) {
    }
}