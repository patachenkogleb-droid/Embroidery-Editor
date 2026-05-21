import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.ColorPicker;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;

public class MouseController {

    private DrawingManager drawingManager;
    private EmbroideryModel model;
    private GraphicsContext gc;
    private ColorPicker colorPicker;

    public MouseController(DrawingManager drawingManager, EmbroideryModel model, GraphicsContext gc, ColorPicker colorPicker) {
        this.drawingManager = drawingManager;
        this.model = model;
        this.gc = gc;
        this.colorPicker = colorPicker;
    }

    public void handleMouseAction(MouseEvent event) {
        int gridX = (int) (event.getX() / model.getCellSize());
        int gridY = (int) (event.getY() / model.getCellSize());

        if (gridX < 0 || gridX >= model.getWidth() || gridY < 0 || gridY >= model.getHeight()) {
            return;
        }

        if (event.getButton() == MouseButton.PRIMARY) {
            Color selectedColor = colorPicker.getValue();
            drawingManager.drawCross(gridX, gridY, selectedColor);
        } else if (event.getButton() == MouseButton.SECONDARY) {
            model.setStitch(gridX, gridY, EmbroideryModel.EMPTY);
            gc.clearRect(gridX * model.getCellSize(), gridY * model.getCellSize(), model.getCellSize(), model.getCellSize());
        }
    }
}