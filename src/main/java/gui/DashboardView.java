package gui;

import javafx.scene.control.*;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.*;
import javafx.geometry.Pos;
import javafx.stage.FileChooser;
import java.io.File;
import java.util.function.Consumer;
import static gui.UI.*;

class DashboardView extends VBox {
    private File source, destination;
    private final Label name = label("Drop a file here","headline");
    private final Label detail = label("Choose any file to compress it locally.","muted");
    private final Label path = label("Choose a file first","muted");
    private final Label status = label("","notice");
    private final Button action = button("Compress file","primary",this::process);
    private final Button pack = button("Compress","mode",()-> mode(false));
    private final Button unpack = button("Decompress","mode",()-> mode(true));
    private final VBox results = new VBox(16);
    private final VBox controls;
    private final Consumer<Report> onReport;
    private boolean extract;

    DashboardView(Consumer<Report> onReport) {
        this.onReport = onReport;
        setSpacing(14);
        HBox modes = row(pack, unpack);
        modes.getStyleClass().add("modes");
        modes.setSpacing(3);
        Button browse = button("Browse files","outline",()->{
            File f = choose(this);
            if (f != null) select(f, isArchive(f) || (source == null && extract));
        });
        VBox drop = new VBox(12, folder(92), name, detail, browse);
        drop.setAlignment(Pos.CENTER);
        drop.getStyleClass().add("drop");
        drop.setOnDragOver(e -> {
            if (e.getDragboard().hasFiles()) e.acceptTransferModes(TransferMode.COPY);
            e.consume();
        });
        drop.setOnDragDropped(e -> {
            var files = e.getDragboard().getFiles();
            boolean valid = files != null && files.size() == 1 && files.get(0).isFile();
            if (valid) select(files.get(0), isArchive(files.get(0)) || (source == null && extract));
            else status.setText("Drop one regular file at a time.");
            e.setDropCompleted(valid);
            e.consume();
        });
        path.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(path, Priority.ALWAYS);
        Button change = button("Change…","outline", this::change);
        change.disableProperty().bind(action.disabledProperty());
        controls = card(row(label("File operation","heading"),space(),modes), drop,
                row(label("Save as","strong"),path,change), row(space(),action));
        status.setWrapText(true);
        getChildren().addAll(controls,status,results);
        mode(false);
    }

    private boolean isArchive(File file) {
        return file.getName().toLowerCase(java.util.Locale.ROOT).endsWith(".huff");
    }

    void select(File file, boolean extract) {
        source = file.getAbsoluteFile();
        name.setText(source.getName());
        name.setTooltip(new Tooltip(source.toString()));
        detail.setText(size(source.length()) + "    /    " + source.getParent());
        mode(extract);
    }

    private void mode(boolean decompress) {
        extract = decompress;
        pack.setStyle(!extract ? "-fx-background-color: white;" : "");
        unpack.setStyle(extract ? "-fx-background-color: white;" : "");
        action.setText(extract ? "Decompress file" : "Compress file");
        action.setDisable(source == null);
        status.setText("");
        results.getChildren().clear();
        onReport.accept(null);
        if (source == null) {
            detail.setText(extract ? "Choose a HUFF archive to restore." : "Choose any file to compress it locally.");
            return;
        }
        if (!extract) {
            suggest(source.getName(), ".huff");
            return;
        }
        action.setDisable(true);
        path.setText("Reading header…");
        run(controls, status, "Checking archive…", () -> new algorithm.HuffmanDecompressor().readHeader(source), h -> {
            String ext = h.getExtension();
            //never use paths from an archive
            if (!ext.matches("[\\p{L}\\p{N}_+-]{1,64}")) ext = ext.isEmpty() ? "" : "bin";
            String base = source.getName().replaceFirst("(?i)\\.huff$", "");
            if (!ext.isEmpty() && base.endsWith("." + ext)) base = base.substring(0,base.length()-ext.length()-1);
            suggest(base + "_restored",ext.isEmpty() ? "" : "." + ext);
            status.setText("Original size   " + size(h.getOriginalSize()) + "     /     " + h.getUniqueBytes() + " distinct bytes");
            action.setDisable(false);
        });
    }

    private void suggest(String base, String suffix) {
        File f = new File(source.getParentFile(), base + suffix);
        for (int i = 2; f.exists(); i++) f = new File(source.getParentFile(), base + "_" + i + suffix);
        setDestination(f);
    }

    private void setDestination(File file) {
        destination = file;
        path.setText(file.toString());
        path.setTooltip(new Tooltip(file.toString()));
    }

    private void change() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Choose a new output file");
        chooser.setInitialFileName(destination.getName());
        if (destination.getParentFile().isDirectory()) chooser.setInitialDirectory(destination.getParentFile());
        File f = chooser.showSaveDialog(getScene().getWindow());
        if (f != null && f.exists()) status.setText("Choose a new name. HUFF keeps existing files intact.");
        else if (f != null) setDestination(f);
    }

    private void process() {
        File input = source, output = destination;
        boolean restore = extract;
        results.getChildren().clear();
        onReport.accept(null);
        run(controls,status,restore ? "Restoring file…" : "Compressing file…",
                () -> Report.process(input,output,restore), r -> {
            status.setText("Saved   " + output.getName());
            onReport.accept(r);
            Button open = button("Open folder","outline",()-> {
                try { java.awt.Desktop.getDesktop().open(output.getParentFile()); }
                catch (Exception e) { status.setText(output.toString()); }
            });
            results.getChildren().add(row(label("File statistics","heading"),space(),open));
            long n = r.header.getOriginalSize();
            double saving = n == 0 ? 0 : 100.0*(n-r.compressed)/n;
            HBox stats = row(metric("Original",size(n)), metric("Archive",size(r.compressed)),
                    metric(saving < 0 ? "Growth" : "Saved",n == 0 ? "N/A" : fmt("%.1f%%",Math.abs(saving))),
                    metric("Time",fmt("%.1f ms",r.ms)));
            results.getChildren().add(stats);
            results.getChildren().add(label(fmt("Ratio   %.3f : 1      •      Header   %,d B      •      Data   %,d B",
                    (double)n/r.compressed,r.header.getHeaderSize(),r.compressed-r.header.getHeaderSize()),"muted"));
            long max = Math.max(n,r.compressed);
            results.getChildren().add(card(bar("Original",n,max),bar("Archive",r.compressed,max)));
            action.setDisable(true);
        });
    }

    private VBox metric(String title, String value) {
        VBox box = card(label(title,"muted"),label(value,"heading"));
        box.setSpacing(6);
        box.setPrefWidth(180);
        HBox.setHgrow(box,Priority.ALWAYS);
        return box;
    }

    private HBox bar(String text,long n,long max) {
        ProgressBar bar = new ProgressBar((double)n/max);
        bar.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(bar,Priority.ALWAYS);
        Label title = label(text,"strong");
        title.setMinWidth(72);
        return row(title,bar,label(fmt("%,d B",n),"muted"));
    }
}
