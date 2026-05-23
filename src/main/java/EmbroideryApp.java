import javafx.application.Application;
import javafx.geometry.Side;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.geometry.Pos;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;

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

        ContextMenu settingsMenu = new ContextMenu();

        Spinner<Integer> gridSpinner = new Spinner<>(1, 50, 5);
        gridSpinner.setPrefWidth(80);
        HBox spinnerBox = new HBox(10, new Label("Крок сітки:"), gridSpinner);
        spinnerBox.setAlignment(Pos.CENTER_LEFT);
        CustomMenuItem spinnerItem = new CustomMenuItem(spinnerBox);
        spinnerItem.setHideOnClick(false);

        gridSpinner.valueProperty().addListener((obs, oldVal, newVal) -> {
            uiManager.drawGrid(newVal, GRID_WIDTH, GRID_HEIGHT, CELL_SIZE);
        });

        CheckBox gridToggleCheck = new CheckBox("Відображати сітку");
        gridToggleCheck.setSelected(false);
        CustomMenuItem gridToggleItem = new CustomMenuItem(gridToggleCheck);
        gridToggleItem.setHideOnClick(false);
        gridToggleCheck.setOnAction(e -> uiManager.getGridCanvas().setVisible(gridToggleCheck.isSelected()));

        ColorPicker bgColorPicker = new ColorPicker(Color.WHITE);
        HBox bgBox = new HBox(10, new Label("Колір фону:"), bgColorPicker);
        bgBox.setAlignment(Pos.CENTER_LEFT);
        CustomMenuItem bgItem = new CustomMenuItem(bgBox);
        bgItem.setHideOnClick(false);

        bgColorPicker.setOnAction(e -> {
            String hex = String.format("#%02X%02X%02X",
                    (int) (bgColorPicker.getValue().getRed() * 255),
                    (int) (bgColorPicker.getValue().getGreen() * 255),
                    (int) (bgColorPicker.getValue().getBlue() * 255));
            uiManager.getDrawingArea().setStyle("-fx-border-color: #3C2214; -fx-border-width: 10px; -fx-border-style: solid; -fx-background-color: " + hex + ";");
        });

        CheckBox musicCheck = new CheckBox("Фонова музика");
        musicCheck.setSelected(true);
        CustomMenuItem musicItem = new CustomMenuItem(musicCheck);
        musicItem.setHideOnClick(false);
        musicCheck.setOnAction(e -> musicManager.toggleMusic());

        settingsMenu.getItems().addAll(spinnerItem, gridToggleItem, bgItem, musicItem);

        uiManager.getSettingsButton().setOnAction(e -> {
            settingsMenu.show(uiManager.getSettingsButton(), Side.BOTTOM, 0, 0);
        });
        settingsMenu.setOnShowing(e -> uiManager.getSettingsButton().setStyle("-fx-font-size: 14px; -fx-border-color: #3399FF; -fx-border-width: 2px; -fx-border-radius: 3px;"));
        settingsMenu.setOnHidden(e -> uiManager.getSettingsButton().setStyle("-fx-font-size: 14px;"));
        uiManager.getLoadButton().setOnAction(e -> fileManager.loadEmbroiderySchemeFromFile(primaryStage));
        uiManager.getExitButton().setOnAction(e -> javafx.application.Platform.exit());
        uiManager.getSaveButton().setOnAction(e -> fileManager.saveEmbroideryScheme(primaryStage));

        uiManager.getClearBtn().setOnAction(e -> {
            animationManager.stopAnimation();
            drawingManager.stopAllAnimations();
            model.clear();
            gc.clearRect(0, 0, uiManager.getStitchCanvas().getWidth(), uiManager.getStitchCanvas().getHeight());
        });
        uiManager.getDuplicateBtn().setOnAction(e -> {
            mouseController.setMode(MouseController.EditMode.DUPLICATE_START);
            uiManager.getDuplicateBtn().setStyle("-fx-border-color: #3399FF; -fx-border-width: 2px; -fx-border-radius: 3px;");
        });
        mouseController.setOnModeReset(() -> uiManager.getDuplicateBtn().setStyle(""));

        uiManager.getLeftToRightItem().setOnAction(e -> drawingManager.leftToRightSymmetry());
        uiManager.getRightToLeftItem().setOnAction(e -> drawingManager.rightToLeftSymmetry());
        uiManager.getTopToBottomItem().setOnAction(e -> drawingManager.topToBottomSymmetry());
        uiManager.getBottomToTopItem().setOnAction(e -> drawingManager.bottomToTopSymmetry());
        uiManager.getAutoSymHorizontalCheck().setOnAction(e ->
                mouseController.setAutoSymHorizontal(uiManager.getAutoSymHorizontalCheck().isSelected()));
        uiManager.getAutoSymVerticalCheck().setOnAction(e ->
                mouseController.setAutoSymVertical(uiManager.getAutoSymVerticalCheck().isSelected()));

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

        uiManager.drawGrid(gridSpinner.getValue(), GRID_WIDTH, GRID_HEIGHT, CELL_SIZE);

        animationManager.runIntroAnimation(new java.io.File("src/assets/animation.txt"));
    }

    public static void main(String[] args) {
        launch(args);
    }
}