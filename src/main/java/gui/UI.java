package gui;

import javafx.scene.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.shape.*;
import javafx.scene.paint.*;
import javafx.scene.control.*;
import javafx.geometry.Pos;
import javafx.stage.FileChooser;
import javafx.concurrent.Task;
import java.io.File;
import java.util.Locale;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

class UI {
    static Label label(String text, String style) {
        Label l = new Label(text);
        l.getStyleClass().add(style);
        return l;
    }

    static Button button(String text, String style, Runnable action) {
        Button b = new Button(text);
        b.getStyleClass().add(style);
        b.setOnAction(e -> action.run());
        return b;
    }

    static HBox row(Node... nodes) {
        HBox box = new HBox(12, nodes);
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    static Region space() {
        Region r = new Region();
        HBox.setHgrow(r, Priority.ALWAYS);
        return r;
    }

    static VBox card(Node... nodes) {
        VBox v = new VBox(16, nodes);
        v.getStyleClass().add("card");
        return v;
    }

    static ScrollPane scroll(Node content) {
        ScrollPane pane = new ScrollPane(content);
        pane.setFitToWidth(true);
        return pane;
    }

    static String fmt(String format, Object... args) {
        return String.format(Locale.US, format, args);
    }

    static String size(long bytes) {
        String[] units = {"B","KiB","MiB","GiB","TiB","PiB","EiB"};
        int i = 0;
        double n = bytes;
        while (n >= 1024 && i < units.length - 1) {
            n /= 1024;
            i++;
        }
        return i == 0 ? bytes + " B" : fmt("%.2f %s", n, units[i]);
    }

    static File choose(Node owner) {
        return new FileChooser().showOpenDialog(owner.getScene().getWindow());
    }

    //keep file operations off the javafx thread
    static <T> void run(Node controls, Label status, String message, Callable<T> work, Consumer<T> done) {
        controls.setDisable(true);
        status.setText(message);
        ProgressIndicator spinner = new ProgressIndicator();
        spinner.setMaxSize(18,18);
        status.setGraphic(spinner);
        Task<T> task = new Task<>() {
            protected T call() throws Exception { return work.call(); }
        };
        task.setOnSucceeded(e -> {
            controls.setDisable(false);
            status.setGraphic(null);
            done.accept(task.getValue());
        });
        task.setOnFailed(e -> {
            controls.setDisable(false);
            status.setGraphic(null);
            status.setText("Could not finish. " + task.getException().getMessage());
        });
        new Thread(task, "huff-worker").start();
    }

    static SVGPath shape(String path, String color) {
        SVGPath icon = new SVGPath();
        icon.setContent(path);
        icon.setFill(Color.web(color));
        return icon;
    }

    static final Image ICON = new Image(UI.class.getResource("/huff.png").toExternalForm());

    static ImageView folder(double width) {
        ImageView icon = new ImageView(ICON);
        icon.setPreserveRatio(true);
        icon.setFitWidth(width);
        return icon;
    }
}
