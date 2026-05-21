import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.stage.Window;

public class FileManager {

    private EmbroideryModel model;
    private GraphicsContext gc;
    private DrawingManager dw;
    private Canvas stitchCanvas;

    public FileManager(EmbroideryModel model, GraphicsContext gc, DrawingManager dw, Canvas stitchCanvas) {
        this.model = model;
        this.gc = gc;
        this.dw = dw;
        this.stitchCanvas = stitchCanvas;
    }

    public void saveEmbroideryScheme(Window ownerWindow) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Текстові файли", "*.txt"));
        java.io.File file = fileChooser.showSaveDialog(ownerWindow);

        if (file != null) {
            try (java.io.PrintWriter writer = new java.io.PrintWriter(file)) {
                for (int y = 0; y < model.getHeight(); y++) {
                    for (int x = 0; x < model.getWidth(); x++) {
                        Color c = model.getStitch(x, y);
                        if (c != null && !c.equals(EmbroideryModel.EMPTY)) {
                            writer.println(x + "," + y + "," + c.toString());
                        }
                    }
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    public void loadEmbroiderySchemeFromFile(Window ownerWindow) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Текстові файли", "*.txt"));
        java.io.File file = fileChooser.showOpenDialog(ownerWindow);

        if (file != null) {
            try (java.util.Scanner scanner = new java.util.Scanner(file)) {
                model.clear();
                gc.clearRect(0, 0, stitchCanvas.getWidth(), stitchCanvas.getHeight());

                while (scanner.hasNextLine()) {
                    String line = scanner.nextLine().trim();
                    if (line.isEmpty()) {
                        continue;
                    }

                    String[] parts = line.split(",");
                    if (parts.length == 3) {
                        int x = Integer.parseInt(parts[0]);
                        int y = Integer.parseInt(parts[1]);
                        Color loadedColor = Color.valueOf(parts[2]);

                        dw.drawCross(x, y, loadedColor);
                    }
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }
}