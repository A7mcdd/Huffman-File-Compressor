package gui;

import algorithm.HuffmanCompressor;
import algorithm.HuffmanDecompressor;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import java.io.File;
import java.io.IOException;
import static gui.UI.*;

class QuickView {
    private final File source;
    private final boolean extract;
    private File output;
    private final Label destination = label("", "strong");
    private final Label status = label("", "notice");
    private final Button start;
    private final Button change = button("Change…", "outline", this::chooseOutput);
    private VBox form;

    QuickView(File file, boolean extract) {
        this.source = file.getAbsoluteFile();
        this.extract = extract;
        start = button(extract ? "Extract" : "Compress", "primary", this::process);
    }

    void show(Stage stage) {
        String title = extract ? "Extract archive" : "Compress file";
        Label name = label(source.getName(), "heading");
        name.setTooltip(new Tooltip(source.toString()));
        destination.setWrapText(true);
        status.setWrapText(true);
        form = card(name, label(source.getParent() + "    /    " + size(source.length()), "muted"),
                new Separator(), row(label("Save as", "muted"), space(), change), destination,
                row(space(), start));
        VBox content = new VBox(17, row(folder(48), label("HUFF", "brand"),
                space(), label(title, "heading")), form, status,
                row(space(), button("Close", "outline", () -> { if (!form.isDisabled()) stage.close(); })));
        content.setPadding(new Insets(24));
        stage.setOnCloseRequest(e -> {
            if (form.isDisabled()) e.consume();
        });
        MainApplication.show(stage, scroll(content), 570, 550);
        stage.setTitle("HUFF   /   " + title);
        if (!source.isFile()) {
            start.setDisable(true);
            change.setDisable(true);
            status.setText("The selected file is unavailable.");
        } else if (extract) {
            start.setDisable(true);
            change.setDisable(true);
            run(form, status, "Reading header…", () -> new HuffmanDecompressor().readHeader(source), h -> {
                String ext = h.getExtension();
                //use only a simple suffix from the archive
                if (!ext.matches("[\\p{L}\\p{N}_+-]{1,64}")) ext = ext.isEmpty() ? "" : "bin";
                String base = source.getName().replaceFirst("(?i)\\.huff$", "");
                if (!ext.isEmpty() && base.endsWith("." + ext))
                    base = base.substring(0, base.length() - ext.length() - 1);
                suggest(base + "_restored", ext.isEmpty() ? "" : "." + ext);
                status.setText("Original size   " + size(h.getOriginalSize()));
            });
        } else {
            suggest(source.getName(), ".huff");
        }
    }

    private void suggest(String base, String suffix) {
        File f = new File(source.getParentFile(), base + suffix);
        for (int i = 2; f.exists(); i++)
            f = new File(source.getParentFile(), base + "_" + i + suffix);
        setOutput(f);
    }

    private void setOutput(File file) {
        output = file;
        destination.setText(file.toString());
        change.setDisable(false);
        start.setDisable(false);
    }

    private void chooseOutput() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Save to a new file");
        chooser.setInitialFileName(output.getName());
        chooser.setInitialDirectory(output.getParentFile());
        File f = chooser.showSaveDialog(form.getScene().getWindow());
        if (f == null) return;
        if (f.exists()) {
            status.setText("That name is already taken. Choose another name.");
            return;
        }
        setOutput(f);
        status.setText("");
    }

    private String execute() throws IOException {
        if (extract) {
            new HuffmanDecompressor().decompress(source, output);
            return "Restored   " + size(output.length());
        }
        var result = new HuffmanCompressor().compress(source, output);
        return "Compressed   " + size(result.getOriginalSize()) + "  →  " + size(result.getCompressedSize());
    }

    private void process() {
        run(form, status, extract ? "Extracting…" : "Compressing…", this::execute, message -> {
            start.setDisable(true);
            change.setDisable(true);
            status.setText(message + "    /    Saved successfully");
        });
    }
}
