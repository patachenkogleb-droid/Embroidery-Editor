import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.ColorPicker;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;

public class MouseController {

    public enum EditMode {
        DRAW,
        DUPLICATE_START,
        DUPLICATE_END,
        DUPLICATE_PASTE
    }

    private DrawingManager drawingManager;
    private EmbroideryModel model;
    private GraphicsContext gc;
    private GraphicsContext overlayGc;
    private ColorPicker colorPicker;

    private EditMode currentMode = EditMode.DRAW;

    private int selX1, selY1;
    private int selX2, selY2;

    private boolean autoSymHorizontal = false;
    private boolean autoSymVertical = false;

    public MouseController(DrawingManager drawingManager, EmbroideryModel model, GraphicsContext gc, GraphicsContext overlayGc, ColorPicker colorPicker) {
        this.drawingManager = drawingManager;
        this.model = model;
        this.gc = gc;
        this.overlayGc = overlayGc;
        this.colorPicker = colorPicker;
    }

    public void setMode(EditMode mode) {
        this.currentMode = mode;
        clearOverlay();
    }

    public void handleMouseAction(MouseEvent event) {
        int gridX = (int) (event.getX() / model.getCellSize());
        int gridY = (int) (event.getY() / model.getCellSize());

        if (gridX < 0 || gridX >= model.getWidth() || gridY < 0 || gridY >= model.getHeight()) {
            return;
        }

        if (event.getEventType() == MouseEvent.MOUSE_DRAGGED && currentMode != EditMode.DRAW) {
            return;
        }

        if (event.getButton() == MouseButton.SECONDARY) {
            if (currentMode != EditMode.DRAW) {
                setMode(EditMode.DRAW);
            } else {
                applySymmetricAction(gridX, gridY, null, true);
            }
            return;
        }

        if (event.getButton() == MouseButton.PRIMARY) {
            switch (currentMode) {
                case DRAW:
                    Color selectedColor = colorPicker.getValue();
                    applySymmetricAction(gridX, gridY, selectedColor, false);
                    break;
                case DUPLICATE_START:
                    selX1 = gridX;
                    selY1 = gridY;
                    currentMode = EditMode.DUPLICATE_END;
                    drawSelectionOverlay(selX1, selY1, selX1, selY1);
                    break;
                case DUPLICATE_END:
                    selX2 = gridX;
                    selY2 = gridY;
                    currentMode = EditMode.DUPLICATE_PASTE;
                    drawSelectionOverlay(selX1, selY1, selX2, selY2);
                    break;
                case DUPLICATE_PASTE:
                    drawingManager.duplicateSelection(selX1, selY1, selX2, selY2, gridX, gridY);
                    break;
            }
        }
    }

    public void handleMouseMoved(MouseEvent event) {
        if (currentMode != EditMode.DUPLICATE_END && currentMode != EditMode.DUPLICATE_PASTE) {
            return;
        }

        int gridX = (int) (event.getX() / model.getCellSize());
        int gridY = (int) (event.getY() / model.getCellSize());

        if (currentMode == EditMode.DUPLICATE_END) {
            drawSelectionOverlay(selX1, selY1, gridX, gridY);
        } else if (currentMode == EditMode.DUPLICATE_PASTE) {
            drawPastePreview(gridX, gridY);
        }
    }

    private void drawSelectionOverlay(int x1, int y1, int x2, int y2) {
        clearOverlay();
        int minX = Math.min(x1, x2);
        int maxX = Math.max(x1, x2);
        int minY = Math.min(y1, y2);
        int maxY = Math.max(y1, y2);

        int cs = model.getCellSize();
        double w = (maxX - minX + 1) * cs;
        double h = (maxY - minY + 1) * cs;

        overlayGc.setStroke(Color.PURPLE);
        overlayGc.setLineWidth(4);
        overlayGc.strokeRect(minX * cs, minY * cs, w, h);
    }

    private void drawPastePreview(int pasteX, int pasteY) {
        clearOverlay();
        drawSelectionOverlay(selX1, selY1, selX2, selY2);

        int cs = model.getCellSize();
        int width = (Math.max(selX1, selX2) - Math.min(selX1, selX2) + 1) * cs;
        int height = (Math.max(selY1, selY2) - Math.min(selY1, selY2) + 1) * cs;

        overlayGc.setStroke(Color.GREEN);
        overlayGc.setLineWidth(4);
        overlayGc.strokeRect(pasteX * cs, pasteY * cs, width, height);
    }

    private void applySymmetricAction(int x, int y, Color color, boolean isErase) {
        int mirrorX = model.getWidth() - 1 - x;
        int mirrorY = model.getHeight() - 1 - y;

        executeAction(x, y, color, isErase);

        if (autoSymHorizontal) {
            executeAction(mirrorX, y, color, isErase);
        }
        if (autoSymVertical) {
            executeAction(x, mirrorY, color, isErase);
        }
        if (autoSymHorizontal && autoSymVertical) {
            executeAction(mirrorX, mirrorY, color, isErase);
        }
    }

    private void executeAction(int x, int y, Color color, boolean isErase) {
        if (isErase) {
            model.setStitch(x, y, EmbroideryModel.EMPTY);
            gc.clearRect(x * model.getCellSize(), y * model.getCellSize(), model.getCellSize(), model.getCellSize());
        } else {
            drawingManager.drawCross(x, y, color);
        }
    }

    private void clearOverlay() {
        overlayGc.clearRect(0, 0, model.getWidth() * model.getCellSize(), model.getHeight() * model.getCellSize());
    }

    public void setAutoSymHorizontal(boolean autoSymHorizontal) {
        this.autoSymHorizontal = autoSymHorizontal;
    }

    public void setAutoSymVertical(boolean autoSymVertical) {
        this.autoSymVertical = autoSymVertical;
    }
}