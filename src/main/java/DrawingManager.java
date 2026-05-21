
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class DrawingManager {

    private EmbroideryModel model;
    private GraphicsContext gc;
    private final java.util.List<javafx.animation.Transition> activeTransitions = new java.util.ArrayList<>();

    public DrawingManager(EmbroideryModel model, GraphicsContext gc) {
        this.model = model;
        this.gc = gc;
    }

    public void drawCross(int gridX, int gridY, Color color) {
        Color currentColor = model.getStitch(gridX, gridY);
        if (color.equals(currentColor)) {
            return;
        }

        model.setStitch(gridX, gridY, color);

        double padding = 2.0;
        double startX = gridX * model.getCellSize() + padding;
        double startY = gridY * model.getCellSize() + padding;
        double endX = (gridX + 1) * model.getCellSize() - padding;
        double endY = (gridY + 1) * model.getCellSize() - padding;

        javafx.animation.Transition transition = new javafx.animation.Transition() {
            {
                setCycleDuration(javafx.util.Duration.seconds(0.3));
            }

            int cellSize = model.getCellSize();

            @Override
            protected void interpolate(double frac) {
                gc.clearRect(gridX * cellSize, gridY * cellSize, cellSize, cellSize);
                gc.setStroke(color);
                gc.setLineWidth(2.5);

                if (frac <= 0.5) {
                    double p1 = frac * 2.0;
                    double curX = startX + (endX - startX) * p1;
                    double curY = startY + (endY - startY) * p1;
                    gc.strokeLine(startX, startY, curX, curY);
                } else {
                    gc.strokeLine(startX, startY, endX, endY);
                    double p2 = (frac - 0.5) * 2.0;
                    double curX = startX + (endX - startX) * p2;
                    double curY = endY - (endY - startY) * p2;
                    gc.strokeLine(startX, endY, curX, curY);
                }
            }
        };
        transition.setOnFinished(e -> activeTransitions.remove(transition));
        activeTransitions.add(transition);
        transition.play();
    }

    public void stopAllAnimations() {
        for (javafx.animation.Transition t : new java.util.ArrayList<>(activeTransitions)) {
            t.stop();
        }
        activeTransitions.clear();
    }

    public void leftToRightSymmetry() {
        int midX = model.getWidth() / 2;
        int cellSize = model.getCellSize();

        for (int y = 0; y < model.getHeight(); y++) {
            for (int x = midX + 1; x < model.getWidth(); x++) {
                model.setStitch(x, y, EmbroideryModel.EMPTY);
                gc.clearRect(x * cellSize, y * cellSize, cellSize, cellSize);
            }
        }

        for (int y = 0; y < model.getHeight(); y++) {
            for (int x = 0; x <= midX; x++) {
                Color c = model.getStitch(x, y);
                if (c != null && !c.equals(EmbroideryModel.EMPTY)) {
                    int mirrorX = model.getWidth() - 1 - x;
                    drawCross(mirrorX, y, c);
                }
            }
        }
    }

    public void rightToLeftSymmetry() {
        int midX = model.getWidth() / 2;
        int cellSize = model.getCellSize();

        for (int y = 0; y < model.getHeight(); y++) {
            for (int x = 0; x < midX; x++) {
                model.setStitch(x, y, EmbroideryModel.EMPTY);
                gc.clearRect(x * cellSize, y * cellSize, cellSize, cellSize);
            }
        }

        for (int y = 0; y < model.getHeight(); y++) {
            for (int x = midX; x < model.getWidth(); x++) {
                Color c = model.getStitch(x, y);
                if (c != null && !c.equals(EmbroideryModel.EMPTY)) {
                    int mirrorX = model.getWidth() - 1 - x;
                    drawCross(mirrorX, y, c);
                }
            }
        }
    }

    public void topToBottomSymmetry() {
        int midY = model.getHeight() / 2;
        int cellSize = model.getCellSize();

        for (int y = midY + 1; y < model.getHeight(); y++) {
            for (int x = 0; x < model.getWidth(); x++) {
                model.setStitch(x, y, EmbroideryModel.EMPTY);
                gc.clearRect(x * cellSize, y * cellSize, cellSize, cellSize);
            }
        }

        for (int y = 0; y <= midY; y++) {
            for (int x = 0; x < model.getWidth(); x++) {
                Color c = model.getStitch(x, y);
                if (c != null && !c.equals(EmbroideryModel.EMPTY)) {
                    int mirrorY = model.getHeight() - 1 - y;
                    drawCross(x, mirrorY, c);
                }
            }
        }
    }

    public void bottomToTopSymmetry() {
        int midY = model.getHeight() / 2;
        int cellSize = model.getCellSize();

        for (int y = 0; y < midY; y++) {
            for (int x = 0; x < model.getWidth(); x++) {
                model.setStitch(x, y, EmbroideryModel.EMPTY);
                gc.clearRect(x * cellSize, y * cellSize, cellSize, cellSize);
            }
        }

        for (int y = midY; y < model.getHeight(); y++) {
            for (int x = 0; x < model.getWidth(); x++) {
                Color c = model.getStitch(x, y);
                if (c != null && !c.equals(EmbroideryModel.EMPTY)) {
                    int mirrorY = model.getHeight() - 1 - y;
                    drawCross(x, mirrorY, c);
                }
            }
        }
    }

    public void duplicateSelection(int startX, int startY, int endX, int endY, int pasteX, int pasteY) {
        int minX = Math.min(startX, endX);
        int maxX = Math.max(startX, endX);
        int minY = Math.min(startY, endY);
        int maxY = Math.max(startY, endY);

        int width = maxX - minX + 1;
        int height = maxY - minY + 1;

        Color[][] buffer = new Color[height][width];

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                buffer[y][x] = model.getStitch(minX + x, minY + y);
            }
        }

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int targetX = pasteX + x;
                int targetY = pasteY + y;

                if (targetX < model.getWidth() && targetY < model.getHeight()) {
                    Color c = buffer[y][x];
                    if (c == null || c.equals(EmbroideryModel.EMPTY)) {
                        model.setStitch(targetX, targetY, EmbroideryModel.EMPTY);
                        gc.clearRect(targetX * model.getCellSize(), targetY * model.getCellSize(), model.getCellSize(), model.getCellSize());
                    } else {
                        drawCross(targetX, targetY, c);
                    }
                }
            }
        }
    }
}