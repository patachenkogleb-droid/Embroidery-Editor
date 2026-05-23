import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import lombok.Getter;

@Getter
public class UIManager {

    private Scene mainScene;
    private VBox sideMenu;
    private Canvas stitchCanvas;
    private Canvas overlayCanvas;
    private Canvas gridCanvas;
    private StackPane drawingArea;

    private Button startButton;
    private Button loadButton;
    private Button settingsButton;
    private Button exitButton;

    private ColorPicker colorPicker;
    private Button saveButton;
    private Button clearBtn;
    private Button mirrorBtn;
    private Button duplicateBtn;

    private MenuItem leftToRightItem;
    private MenuItem rightToLeftItem;
    private MenuItem topToBottomItem;
    private MenuItem bottomToTopItem;
    private CheckMenuItem autoSymHorizontalItem;
    private CheckMenuItem autoSymVerticalItem;

    private GridPane editorGrid;

    public UIManager(int gridWidth, int gridHeight, int cellSize) {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-image: url('file:src/assets/background.jpg'); -fx-background-size: cover;");

        StackPane drawingArea = buildDrawingArea(gridWidth, gridHeight, cellSize);
        root.setCenter(drawingArea);

        initSystemButtons();
        initEditorButtons();

        sideMenu = new VBox(15);
        sideMenu.setPrefWidth(360);
        sideMenu.setPadding(new Insets(20));

        Region initialSpacer = new Region();
        VBox.setVgrow(initialSpacer, Priority.ALWAYS);

        sideMenu.getChildren().addAll(startButton, initialSpacer, loadButton, settingsButton, exitButton);
        root.setLeft(sideMenu);

        mainScene = new Scene(root, 1280, 720);
    }

    private StackPane buildDrawingArea(int width, int height, int cellSize) {
        drawingArea = new StackPane();

        stitchCanvas = new Canvas(width * cellSize, height * cellSize);
        gridCanvas = new Canvas(width * cellSize, height * cellSize);
        gridCanvas.setMouseTransparent(true);
        gridCanvas.setVisible(false);
        overlayCanvas = new Canvas(width * cellSize, height * cellSize);
        overlayCanvas.setMouseTransparent(true);

        drawingArea.setStyle("-fx-border-color: #3C2214; -fx-border-width: 10px; -fx-border-style: solid; -fx-background-color: #FFFFFF;");
        drawingArea.getChildren().addAll(gridCanvas, stitchCanvas, overlayCanvas);

        return drawingArea;
    }

    private void initSystemButtons() {
        startButton = new Button("Створити\n" +
                "орнамент");
        loadButton = new Button("Завантажити орнамент з файлу");
        settingsButton = new Button("Налаштування");
        exitButton = new Button("Закрити програму");

        Button[] systemButtons = {startButton, loadButton, settingsButton, exitButton};
        for (Button btn : systemButtons) {
            btn.setMaxWidth(Double.MAX_VALUE);
            btn.setMinHeight(45);
            btn.setStyle("-fx-font-size: 14px;");
        }

        startButton.setMaxWidth(Double.MAX_VALUE);
        startButton.setMinHeight(200);
        startButton.setStyle(
                "-fx-background-color: rgba(255, 255, 255, 0.85);" +
                        "-fx-border-color: #3C2214;" +
                        "-fx-border-width: 2px;" +
                        "-fx-border-radius: 10px;" +
                        "-fx-background-radius: 10px;" +
                        "-fx-font-size: 28px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #3C2214;" +
                        "-fx-cursor: hand;"
        );    }

    private void initEditorButtons() {
        colorPicker = new ColorPicker();
        colorPicker.setOpacity(0);

        editorGrid = new GridPane();
        editorGrid.setAlignment(Pos.CENTER);
        editorGrid.setHgap(20);
        editorGrid.setVgap(20);
        editorGrid.setPadding(new Insets(0, 0, 10, 0));

        Button colorBtn = new Button();
        mirrorBtn = new Button();
        duplicateBtn = new Button();
        clearBtn = new Button();

        Button[] editorBtns = {colorBtn, mirrorBtn, duplicateBtn, clearBtn};
        for (Button btn : editorBtns) {
            btn.setPrefSize(100, 100);
        }

        ImageView colorIcon = new ImageView(new Image("file:src/assets/color.png"));
        ImageView mirrorIcon = new ImageView(new Image("file:src/assets/mirror1.png"));
        ImageView duplicateIcon = new ImageView(new Image("file:src/assets/duplicate.png"));
        ImageView clearIcon = new ImageView(new Image("file:src/assets/clear.png"));

        ImageView[] icons = {colorIcon, mirrorIcon, duplicateIcon, clearIcon};
        for (ImageView icon : icons) {
            icon.setFitWidth(60);
            icon.setFitHeight(60);
            icon.setPreserveRatio(true);
        }

        colorBtn.setGraphic(colorIcon);
        mirrorBtn.setGraphic(mirrorIcon);
        duplicateBtn.setGraphic(duplicateIcon);
        clearBtn.setGraphic(clearIcon);

        StackPane stackColor = new StackPane(colorPicker, colorBtn);
        stackColor.setMaxSize(100, 100);

        editorGrid.add(stackColor, 0, 0);
        editorGrid.add(mirrorBtn, 1, 0);
        editorGrid.add(duplicateBtn, 0, 1);
        editorGrid.add(clearBtn, 1, 1);

        saveButton = new Button("Зберегти схему");
        saveButton.setMaxWidth(Double.MAX_VALUE);
        saveButton.setMinHeight(45);
        saveButton.setStyle("-fx-font-size: 14px;");

        ContextMenu mirrorMenu = new ContextMenu();
        leftToRightItem = new MenuItem("Ліву половину на праву");
        rightToLeftItem = new MenuItem("Праву половину на ліву");
        topToBottomItem = new MenuItem("Верхню половину на нижню");
        bottomToTopItem = new MenuItem("Нижню половину на верхню");

        autoSymHorizontalItem = new CheckMenuItem("Авто-симетрія: Горизонтальна");
        autoSymVerticalItem = new CheckMenuItem("Авто-симетрія: Вертикальна");

        mirrorMenu.getItems().addAll(
                leftToRightItem, rightToLeftItem, topToBottomItem, bottomToTopItem,
                new SeparatorMenuItem(),
                autoSymHorizontalItem, autoSymVerticalItem
        );;

        mirrorBtn.setOnAction(e -> mirrorMenu.show(mirrorBtn, javafx.geometry.Side.BOTTOM, 0, 0));
        colorBtn.setOnAction(e -> colorPicker.show());
    }

    public void switchToEditorMode() {
        sideMenu.setAlignment(Pos.TOP_CENTER);
        sideMenu.getChildren().clear();

        Region editorSpacer = new Region();
        VBox.setVgrow(editorSpacer, Priority.ALWAYS);

        sideMenu.getChildren().addAll(editorGrid, saveButton, editorSpacer, loadButton, settingsButton, exitButton);
    }

    public void drawGrid(int step, int width, int height, int cellSize) {
        GraphicsContext gc = gridCanvas.getGraphicsContext2D();
        gc.clearRect(0, 0, gridCanvas.getWidth(), gridCanvas.getHeight());
        if (step <= 0) return;

        int midX = width / 2;
        int midY = height / 2;

        gc.setLineWidth(1.0);

        for (int i = 0; i < width; i++) {
            if (Math.abs(i - midX) % step == 0) {
                gc.setStroke(i == midX ? javafx.scene.paint.Color.BLACK : javafx.scene.paint.Color.LIGHTGRAY);
                double lineX = i * cellSize + cellSize / 2.0;
                gc.strokeLine(lineX, 0, lineX, height * cellSize);
            }
        }

        for (int j = 0; j < height; j++) {
            if (Math.abs(j - midY) % step == 0) {
                gc.setStroke(j == midY ? javafx.scene.paint.Color.BLACK : javafx.scene.paint.Color.LIGHTGRAY);
                double lineY = j * cellSize + cellSize / 2.0;
                gc.strokeLine(0, lineY, width * cellSize, lineY);
            }
        }
    }
}