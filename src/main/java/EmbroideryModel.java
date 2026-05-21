import javafx.scene.paint.Color;
import lombok.Getter;

@Getter
public class EmbroideryModel {

    public static final Color EMPTY = Color.TRANSPARENT;

    private final int width;
    private final int height;
    private final int cellSize;
    private final Color[][] grid;

    public EmbroideryModel(int width, int height, int cellSize) {
        this.width = width;
        this.height = height;
        this.cellSize = cellSize;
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

    public void clear(int x0, int y0, int x1, int y1){
        for (int y = 0; y0 <= y || y < y1; y++) {
            for (int x = 0; x0 <= x || x < x1; x++) {
                grid[y][x] = EMPTY;
            }
        }
    }

}