package gui;

import javafx.application.Application;
import javafx.scene.*;
import javafx.stage.Stage;
import java.io.File;

public class MainApplication extends Application {
    public void start(Stage stage) {
        //explorer passes the operation and the selected file
        var args = getParameters().getRaw();
        if (args.size() == 2) {
            String mode = args.get(0);
            if (mode.equals("--compress") || mode.equals("--decompress")) {
                new QuickView(new File(args.get(1)), mode.equals("--decompress")).show(stage);
                return;
            }
        }

        show(stage, new MainView(), 1210, 800);
        stage.setMaximized(true);
    }

    static void show(Stage stage, Parent root, int width, int height) {
        Scene scene = new Scene(root, width, height);
        scene.getStylesheets().add(MainApplication.class.getResource("/huff.css").toExternalForm());
        stage.setScene(scene);
        stage.setTitle("HUFF   /   Huffman File Compressor");
        stage.setMinWidth(Math.min(width, 925));
        stage.setMinHeight(530);
        stage.getIcons().add(UI.ICON);
        stage.show();
    }
}
