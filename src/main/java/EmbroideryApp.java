import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

public class EmbroideryApp extends Application {

    private static final int CELL_SIZE = 20;
    private static final int GRID_WIDTH = 45;
    private static final int GRID_HEIGHT = 35;

    ColorPicker colorPicker = new ColorPicker();

    private EmbroideryModel model;
    private Canvas stitchCanvas;
    private GraphicsContext gc;
    private Timeline nameTimeline;
    private DrawingManager drawingManager;
    private FileManager fileManager;

    @Override
    public void start(Stage primaryStage) {
        model = new EmbroideryModel(GRID_WIDTH, GRID_HEIGHT, CELL_SIZE);
        nameTimeline = new Timeline();

        BorderPane root = new BorderPane();

        StackPane drawingArea = createDrawingArea();
        root.setCenter(drawingArea);

        drawingManager = new DrawingManager(model, gc);
        fileManager = new FileManager(model, gc, drawingManager, stitchCanvas);

        VBox sideMenu = createSideMenu();
        root.setLeft(sideMenu);

        Scene scene = new Scene(root, 1280, 720);
        primaryStage.setTitle("Схема вишивки - Автор: П'ятаченко Гліб");
        primaryStage.setScene(scene);
        primaryStage.show();

        runIntroAnimation(new java.io.File("src/assets/animation.txt"));
    }

    private VBox createSideMenu() {
        VBox menu = new VBox(15);
        menu.setPrefWidth(360);
        menu.setPadding(new javafx.geometry.Insets(20));

        Button startButton = new Button("Старт");
        Button loadButton = new Button("Завантажити орнамент з файлу");
        Button musicButton = new Button("Увімкнути/Вимкнути музику");
        Button exitButton = new Button("Закрити програму");

        Button[] systemButtons = {startButton, loadButton, musicButton, exitButton};
        for (Button btn : systemButtons) {
            btn.setMaxWidth(Double.MAX_VALUE);
            btn.setMinHeight(45);
            btn.setStyle("-fx-font-size: 14px;");
        }

        startButton.setOnAction(event -> {
            nameTimeline.stop();
            model.clear();
            gc.clearRect(0, 0, stitchCanvas.getWidth(), stitchCanvas.getHeight());

            menu.setAlignment(javafx.geometry.Pos.TOP_CENTER);

            colorPicker = new ColorPicker();
            colorPicker.setOpacity(0);

            GridPane editorGrid = new GridPane();
            editorGrid.setAlignment(javafx.geometry.Pos.CENTER);
            editorGrid.setHgap(20);
            editorGrid.setVgap(20);
            editorGrid.setPadding(new javafx.geometry.Insets(0, 0, 10, 0));

            Button colorBtn = new Button();
            Button mirrorBtn = new Button();
            Button duplicateBtn = new Button();
            Button clearBtn = new Button();

            Button[] editorButtons = {colorBtn, mirrorBtn, duplicateBtn, clearBtn};
            for (Button btn : editorButtons) {
                btn.setPrefSize(100, 100);
            }

            ImageView colorIcon = new ImageView(new Image("file:src/assets/color.jpg"));
            ImageView mirrorIcon = new ImageView(new Image("file:src/assets/mirror1.png"));
            ImageView duplicateIcon = new ImageView(new Image("file:src/assets/duplicate.png"));
            ImageView clearIcon = new ImageView(new Image("file:src/assets/clear.png"));

            ImageView[] icons = {colorIcon, mirrorIcon, duplicateIcon, clearIcon};
            for (ImageView icon : icons) {
                icon.setFitWidth(48);
                icon.setFitHeight(48);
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

            Button saveButton = new Button("Зберегти схему");
            saveButton.setMaxWidth(Double.MAX_VALUE);
            saveButton.setMinHeight(45);
            saveButton.setStyle("-fx-font-size: 14px;");

            Region spacer = new Region();
            VBox.setVgrow(spacer, Priority.ALWAYS);

            menu.getChildren().remove(startButton);
            menu.getChildren().add(0, editorGrid);
            menu.getChildren().add(1, saveButton);
            menu.getChildren().add(2, spacer);

            colorBtn.setOnAction(e -> colorPicker.show());

            clearBtn.setOnAction(e -> {
                model.clear();
                gc.clearRect(0, 0, stitchCanvas.getWidth(), stitchCanvas.getHeight());
            });

            mirrorBtn.setOnAction(e -> {
                ContextMenu mirrorMenu = new ContextMenu();

                MenuItem leftToRight = new MenuItem("Ліву половину на праву");
                MenuItem rightToLeft = new MenuItem("Праву половину на ліву");
                MenuItem topToBottom = new MenuItem("Верхню половину на нижню");
                MenuItem bottomToTop = new MenuItem("Нижню половину на верхню");

                leftToRight.setOnAction(ae -> drawingManager.leftToRightSymmetry());
                rightToLeft.setOnAction(ae -> drawingManager.rightToLeftSymmetry());
                topToBottom.setOnAction(ae -> drawingManager.topToBottomSymmetry());
                bottomToTop.setOnAction(ae -> drawingManager.bottomToTopSymmetry());

                mirrorMenu.getItems().addAll(leftToRight, rightToLeft, topToBottom, bottomToTop);
                mirrorMenu.show(mirrorBtn, javafx.geometry.Side.BOTTOM, 0, 0);
            });

            saveButton.setOnAction(e -> {
                fileManager.saveEmbroideryScheme(saveButton.getScene().getWindow());
            });

            stitchCanvas.setOnMouseClicked(ev -> handleMouseAction(ev));
            stitchCanvas.setOnMouseDragged(ev -> handleMouseAction(ev));
        });

        loadButton.setOnAction(event -> {
            fileManager.loadEmbroiderySchemeFromFile(loadButton.getScene().getWindow());
        });

        musicButton.setOnAction(event -> {});

        exitButton.setOnAction(event -> javafx.application.Platform.exit());

        menu.getChildren().addAll(startButton, loadButton, musicButton, exitButton);

        return menu;
    }

    private StackPane createDrawingArea() {
        StackPane layers = new StackPane();

        Image fabricImage = new Image("file:src/assets/background.png");
        ImageView backgroundLayer = new ImageView(fabricImage);

        backgroundLayer.setFitWidth(GRID_WIDTH * CELL_SIZE);
        backgroundLayer.setFitHeight(GRID_HEIGHT * CELL_SIZE);

        stitchCanvas = new Canvas(GRID_WIDTH * CELL_SIZE, GRID_HEIGHT * CELL_SIZE);
        gc = stitchCanvas.getGraphicsContext2D();

        StackPane.setMargin(stitchCanvas, new javafx.geometry.Insets(10));
        StackPane.setMargin(backgroundLayer, new javafx.geometry.Insets(10));

        layers.getChildren().addAll(backgroundLayer, stitchCanvas);
        return layers;
    }

    private void runIntroAnimation(java.io.File file) {
        java.util.List<String[]> stitches = new java.util.ArrayList<>();
        try (java.util.Scanner scanner = new java.util.Scanner(file)) {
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

        new Thread(() -> {
            try {
                for (int i = 0; i < stitches.size(); i += 4) {
                    final int index = i;

                    javafx.application.Platform.runLater(() -> {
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

    private void handleMouseAction(javafx.scene.input.MouseEvent event) {
        int gridX = (int) (event.getX() / CELL_SIZE);
        int gridY = (int) (event.getY() / CELL_SIZE);

        if (gridX < 0 || gridX >= GRID_WIDTH || gridY < 0 || gridY >= GRID_HEIGHT) {
            return;
        }

        if (event.getButton() == javafx.scene.input.MouseButton.PRIMARY) {
            Color selectedColor = colorPicker.getValue();
            drawingManager.drawCross(gridX, gridY, selectedColor);
        } else if (event.getButton() == javafx.scene.input.MouseButton.SECONDARY) {
            model.setStitch(gridX, gridY, EmbroideryModel.EMPTY);
            gc.clearRect(gridX * CELL_SIZE, gridY * CELL_SIZE, CELL_SIZE, CELL_SIZE);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}