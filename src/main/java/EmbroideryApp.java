import javafx.application.Application;
import javafx.scene.canvas.GraphicsContext;
import javafx.stage.Stage;

public class EmbroideryApp extends Application {

    private static final int CELL_SIZE = 20;
    private static final int GRID_WIDTH = 45;
    private static final int GRID_HEIGHT = 35;

    @Override
    public void start(Stage primaryStage) {
        EmbroideryModel model = new EmbroideryModel(GRID_WIDTH, GRID_HEIGHT, CELL_SIZE);
        UIManager uiManager = new UIManager(GRID_WIDTH, GRID_HEIGHT, CELL_SIZE);
        GraphicsContext gc = uiManager.getStitchCanvas().getGraphicsContext2D();
        DrawingManager drawingManager = new DrawingManager(model, gc);
        FileManager fileManager = new FileManager(model, gc, drawingManager, uiManager.getStitchCanvas());
        MusicManager musicManager = new MusicManager("src/assets/music.mp3");
        AnimationManager animationManager = new AnimationManager(drawingManager);
        GraphicsContext overlayGc = uiManager.getOverlayCanvas().getGraphicsContext2D();
        MouseController mouseController = new MouseController(drawingManager, model, gc, overlayGc, uiManager.getColorPicker());

        musicManager.startMusic();

        uiManager.getStartButton().setOnAction(e -> {
            animationManager.stopAnimation();
            drawingManager.stopAllAnimations();
            uiManager.switchToEditorMode();
            model.clear();
            gc.clearRect(0, 0, uiManager.getStitchCanvas().getWidth(), uiManager.getStitchCanvas().getHeight());
        });

        uiManager.getLoadButton().setOnAction(e -> fileManager.loadEmbroiderySchemeFromFile(primaryStage));
        uiManager.getMusicButton().setOnAction(e -> musicManager.toggleMusic());
        uiManager.getExitButton().setOnAction(e -> javafx.application.Platform.exit());

        uiManager.getSaveButton().setOnAction(e -> fileManager.saveEmbroideryScheme(primaryStage));
        uiManager.getClearBtn().setOnAction(e -> {
            model.clear();
            gc.clearRect(0, 0, uiManager.getStitchCanvas().getWidth(), uiManager.getStitchCanvas().getHeight());
        });
        uiManager.getDuplicateBtn().setOnAction(e -> {
            mouseController.setMode(MouseController.EditMode.DUPLICATE_START);
        });
        uiManager.getLeftToRightItem().setOnAction(e -> drawingManager.leftToRightSymmetry());
        uiManager.getRightToLeftItem().setOnAction(e -> drawingManager.rightToLeftSymmetry());
        uiManager.getTopToBottomItem().setOnAction(e -> drawingManager.topToBottomSymmetry());
        uiManager.getBottomToTopItem().setOnAction(e -> drawingManager.bottomToTopSymmetry());
        uiManager.getAutoSymHorizontalItem().setOnAction(e ->
                mouseController.setAutoSymHorizontal(uiManager.getAutoSymHorizontalItem().isSelected()));

        uiManager.getAutoSymVerticalItem().setOnAction(e ->
                mouseController.setAutoSymVertical(uiManager.getAutoSymVerticalItem().isSelected()));

        uiManager.getStitchCanvas().setOnMouseClicked(mouseController::handleMouseAction);
        uiManager.getStitchCanvas().setOnMouseMoved(mouseController::handleMouseMoved);
        uiManager.getStitchCanvas().setOnMouseDragged(mouseController::handleMouseAction);
        uiManager.getMainScene().addEventFilter(javafx.scene.input.MouseEvent.MOUSE_PRESSED, event -> {
            javafx.event.EventTarget target = event.getTarget();
            if (target != uiManager.getStitchCanvas()) {
                mouseController.setMode(MouseController.EditMode.DRAW);
            }
        });

        primaryStage.setTitle("Схема вишивки - Автор: П'ятаченко Гліб");
        primaryStage.setScene(uiManager.getMainScene());
        primaryStage.show();

        animationManager.runIntroAnimation(new java.io.File("src/assets/animation.txt"));
    }

    public static void main(String[] args) {
        launch(args);
    }
}