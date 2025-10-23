import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;
import java.util.Optional;

/**
 * Simple Canva-like editor in JavaFX.
 * Features:
 *  - Add rectangle, circle, text, and image
 *  - Drag shapes/images/text around the canvas
 *  - Save canvas snapshot as PNG
 *
 * Single-file example for quick prototyping.
 */
public class Main extends Application {

    private double orgSceneX, orgSceneY;
    private double orgTranslateX, orgTranslateY;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Canva-like Editor (JavaFX)");

        BorderPane root = new BorderPane();

        Pane canvas = new Pane();
        canvas.setStyle("-fx-background-color: white; -fx-border-color: #ddd;");
        canvas.setPrefSize(1000, 650);

        ToolBar toolBar = new ToolBar();

        Button addRect = new Button("Add Rectangle");
        addRect.setOnAction(e -> {
            Rectangle r = new Rectangle(120, 80);
            r.setFill(Color.web("#4CAF50", 0.8));
            r.setStroke(Color.BLACK);
            makeDraggable(r);
            r.setLayoutX(50);
            r.setLayoutY(50);
            canvas.getChildren().add(r);
        });

        Button addCircle = new Button("Add Circle");
        addCircle.setOnAction(e -> {
            Circle c = new Circle(50);
            c.setFill(Color.web("#2196F3", 0.8));
            c.setStroke(Color.BLACK);
            makeDraggable(c);
            c.setLayoutX(200);
            c.setLayoutY(200);
            canvas.getChildren().add(c);
        });

        Button addText = new Button("Add Text");
        addText.setOnAction(e -> {
            TextInputDialog dialog = new TextInputDialog("Hello");
            dialog.setTitle("Add Text");
            dialog.setHeaderText("Enter text to add to canvas:");
            Optional<String> res = dialog.showAndWait();
            res.ifPresent(txt -> {
                Text t = new Text(txt);
                t.setFont(Font.font(24));
                t.setStyle("-fx-font-weight: bold;");
                t.setY(100);
                t.setX(100);
                makeDraggable(t);
                enableTextEditOnDoubleClick(t);
                canvas.getChildren().add(t);
            });
        });

        Button addImage = new Button("Add Image");
        addImage.setOnAction(e -> {
            FileChooser chooser = new FileChooser();
            chooser.setTitle("Select Image");
            chooser.getExtensionFilters().addAll(
                    new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif")
            );
            File file = chooser.showOpenDialog(primaryStage);
            if (file != null) {
                Image img = new Image(file.toURI().toString());
                ImageView iv = new ImageView(img);
                iv.setPreserveRatio(true);
                iv.setFitWidth(Math.min(300, img.getWidth()));
                makeDraggable(iv);
                iv.setLayoutX(100);
                iv.setLayoutY(100);
                enableImageResize(iv);
                canvas.getChildren().add(iv);
            }
        });

        Button saveBtn = new Button("Save as PNG");
        saveBtn.setOnAction(e -> {
            FileChooser chooser = new FileChooser();
            chooser.setTitle("Save Canvas");
            chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PNG Image", "*.png"));
            File out = chooser.showSaveDialog(primaryStage);
            if (out != null) {
                SnapshotParameters params = new SnapshotParameters();
                params.setFill(Color.TRANSPARENT);
                javafx.scene.image.WritableImage wi = new javafx.scene.image.WritableImage(
                        (int) canvas.getWidth(), (int) canvas.getHeight());
                canvas.snapshot(params, wi);
                try {
                    ImageIO.write(javafx.embed.swing.SwingFXUtils.fromFXImage(wi, null), "png", out);
                    Alert a = new Alert(Alert.AlertType.INFORMATION, "Saved to: " + out.getAbsolutePath(), ButtonType.OK);
                    a.showAndWait();
                } catch (IOException ex) {
                    ex.printStackTrace();
                    new Alert(Alert.AlertType.ERROR, "Failed to save image: " + ex.getMessage(), ButtonType.OK).showAndWait();
                }
            }
        });

        Button clearBtn = new Button("Clear");
        clearBtn.setOnAction(e -> canvas.getChildren().clear());

        toolBar.getItems().addAll(addRect, addCircle, addText, addImage, new Separator(), saveBtn, clearBtn);

        HBox bottomBar = new HBox();
        bottomBar.setPadding(new Insets(6));
        bottomBar.setSpacing(8);

        Label help = new Label("Tip: Drag items to move. Double-click text to edit. Hold SHIFT and drag corner of image to resize.");
        bottomBar.getChildren().add(help);

        root.setTop(toolBar);
        root.setCenter(canvas);
        root.setBottom(bottomBar);

        Scene scene = new Scene(root, 1100, 740);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // Make nodes draggable
    private void makeDraggable(javafx.scene.Node node) {
        node.setOnMousePressed((MouseEvent t) -> {
            orgSceneX = t.getSceneX();
            orgSceneY = t.getSceneY();
            orgTranslateX = node.getTranslateX();
            orgTranslateY = node.getTranslateY();
            // bring to front when selected
            node.toFront();
        });

        node.setOnMouseDragged((MouseEvent t) -> {
            double offsetX = t.getSceneX() - orgSceneX;
            double offsetY = t.getSceneY() - orgSceneY;
            double newTranslateX = orgTranslateX + offsetX;
            double newTranslateY = orgTranslateY + offsetY;
            node.setTranslateX(newTranslateX);
            node.setTranslateY(newTranslateY);
        });

        node.setOnMouseReleased(e -> {
            // commit translate to layout so snapshot places items correctly
            node.setLayoutX(node.getLayoutX() + node.getTranslateX());
            node.setLayoutY(node.getLayoutY() + node.getTranslateY());
            node.setTranslateX(0);
            node.setTranslateY(0);
        });
    }

    // Allow text double-click to edit
    private void enableTextEditOnDoubleClick(Text t) {
        t.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                TextInputDialog dialog = new TextInputDialog(t.getText());
                dialog.setTitle("Edit Text");
                dialog.setHeaderText("Update text content:");
                Optional<String> res = dialog.showAndWait();
                res.ifPresent(s -> t.setText(s));
            }
        });
    }

    // Enable simple image resize by SHIFT + drag (vertical drag to resize)
    private void enableImageResize(ImageView iv) {
        iv.setOnScroll(e -> {
            double delta = e.getDeltaY();
            double newW = iv.getFitWidth() + delta * 0.1;
            if (newW > 10) iv.setFitWidth(newW);
        });

        // alternative: SHIFT + drag on image corners (simple vertical resize)
        iv.setOnMousePressed(e -> {
            if (e.isShiftDown()) {
                orgSceneY = e.getSceneY();
            }
        });
        iv.setOnMouseDragged(e -> {
            if (e.isShiftDown()) {
                double dy = e.getSceneY() - orgSceneY;
                double newW = Math.max(10, iv.getFitWidth() + dy * 0.5);
                iv.setFitWidth(newW);
                orgSceneY = e.getSceneY();
            }
        });
    }

    public static void main(String[] args) {
        launch(args);
    }
}
