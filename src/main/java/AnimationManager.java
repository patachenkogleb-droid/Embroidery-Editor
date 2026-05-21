import javafx.application.Platform;
import javafx.scene.paint.Color;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class AnimationManager {

    private DrawingManager drawingManager;
    private volatile boolean isRunning = false;

    public AnimationManager(DrawingManager drawingManager) {
        this.drawingManager = drawingManager;
    }

    public void stopAnimation() {
        isRunning = false;
    }

    public void runIntroAnimation(File file) {
        List<String[]> stitches = new ArrayList<>();
        try (Scanner scanner = new Scanner(file)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (!line.isEmpty()) {
                    stitches.add(line.split(","));
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            return;
        }

        isRunning = true;

        new Thread(() -> {
            try {
                for (int i = 0; i < stitches.size() && isRunning; i += 4) {
                    final int index = i;

                    Platform.runLater(() -> {
                        if (!isRunning) {
                            return;
                        }

                        for (int j = 0; j < 4 && (index + j) < stitches.size(); j++) {
                            String[] parts = stitches.get(index + j);
                            if (parts.length == 3) {
                                int x = Integer.parseInt(parts[0]);
                                int y = Integer.parseInt(parts[1]);
                                Color color = Color.valueOf(parts[2]);
                                drawingManager.drawCross(x, y, color);
                            }
                        }
                    });

                    Thread.sleep(70);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }).start();
    }
}