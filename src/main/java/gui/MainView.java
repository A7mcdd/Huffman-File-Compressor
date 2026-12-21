package gui;

import javafx.scene.Node;
import javafx.scene.layout.*;
import javafx.scene.control.*;
import javafx.geometry.Insets;
import static gui.UI.*;

public class MainView extends BorderPane {
    private final String[] titles = {"Dashboard","Encoding table","Huffman tree","Header inspector"};
    private final String[] icons = {
        "M1 1H9V9H1Z M13 1H21V9H13Z M1 13H9V21H1Z M13 13H21V21H13Z",
        "M1 2H21V20H1Z M3 7V12H8V7Z M10 7V12H19V7Z M3 14V18H8V14Z M10 14V18H19V14Z",
        "M8 0H14V6H12V10H19V15H21V21H15V15H17V12H5V15H7V21H1V15H3V10H10V6H8Z",
        "M3 1H16L20 5V21H3Z M6 6V8H15V6Z M6 11V13H17V11Z M6 16V18H14V16Z"};
    private final Button[] links = new Button[titles.length];
    private final Label title = label("Dashboard","title");
    private final BorderPane body = new BorderPane();
    private Report report;
    private final DashboardView dashboard;

    public MainView() {
        VBox side = new VBox(8);
        side.getStyleClass().add("side");
        side.setPrefWidth(230);
        side.setMinWidth(212);
        side.getChildren().addAll(row(folder(44),label("HUFF","brand")),label("WORKSPACE","over"));
        for (int i=0;i<links.length;i++) {
            int index = i;
            if (i == 1) side.getChildren().add(label("ANALYSIS","over"));
            Button b = button(titles[i],"nav",()->open(index));
            b.setGraphic(shape(icons[i],"#775331"));
            b.setMaxWidth(Double.MAX_VALUE);
            links[i] = b;
            side.getChildren().add(b);
        }
        Region spacer = new Region();
        VBox.setVgrow(spacer,Priority.ALWAYS);
        side.getChildren().addAll(spacer,new Separator(),label("HUFF   /   Version 1.0","muted"));
        setLeft(side);
        dashboard = new DashboardView(r -> report = r);
        HBox top = row(title);
        top.setPadding(new Insets(0,0,24,0));
        body.setTop(top);
        body.getStyleClass().add("page");
        setCenter(body);
        open(0);
    }

    private void open(int i) {
        title.setText(titles[i]);
        for (Button b : links) b.getStyleClass().remove("active");
        links[i].getStyleClass().add("active");
        Node page;
        if (i == 0) page = scroll(dashboard);
        else if (report == null) {
            VBox empty = card(folder(62),label("No file to analyze yet","heading"),
                    label("Compress or restore a file to see its " + titles[i].toLowerCase() + ".","muted"),
                    button("Go to dashboard","primary",()->open(0)));
            empty.setMaxHeight(Region.USE_PREF_SIZE);
            page = empty;
        } else if (i == 1) page = Analysis.table(report);
        else if (i == 2) page = new TreeViewPane(report,true);
        else page = Analysis.header(report);
        body.setCenter(page);
    }

}
