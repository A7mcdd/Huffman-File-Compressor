package gui;

import model.HuffmanNode;
import javafx.application.Platform;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;
import javafx.stage.Stage;
import static gui.UI.*;

class TreeViewPane extends VBox {
    private final Report data;
    private final Group drawing = new Group();
    private final ScrollPane pane = new ScrollPane(new Group(drawing));
    private final Label info = label("Choose a byte to follow its path.","strong");
    private final ComboBox<String> select = new ComboBox<>();
    private int leaf;
    private double zoom = 1;
    private String highlight;

    TreeViewPane(Report r,boolean allowWindow) {
        data=r;
        setSpacing(14);
        if(r.header.getRoot()==null) {
            getChildren().add(label("Empty file — no tree to display.","heading"));
            return;
        }
        select.getItems().add("All bytes");
        for (int i=0;i<256;i++) if(r.codes[i]!=null) select.getItems().add(i+"   "+Analysis.symbol(i));
        select.getSelectionModel().selectFirst();
        select.setOnAction(e->{
            String s=select.getValue();
            if(s.equals("All bytes")) {
                highlight=null;
                info.setText("Choose a byte to follow its path.");
            } else {
                int n=Integer.parseInt(s.split(" ")[0]);
                highlight=data.codes[n];
                info.setText("Code   "+highlight+"      /      Frequency   "+data.frequencies[n]);
            }
            render();
        });
        info.setWrapText(true);
        HBox buttons=row(select,button("−","outline",()->scale(zoom/1.3)),
                button("+","outline",()->scale(zoom*1.3)),button("Fit","outline",this::fit),
                button("Reset","outline",()->scale(1)),space());
        if(allowWindow) buttons.getChildren().add(button("New window","outline",()->{
            Stage stage = new Stage();
            TreeViewPane view=new TreeViewPane(data,false);
            view.getStyleClass().add("page");
            MainApplication.show(stage,view,1120,720);
            stage.setMaximized(true);
        }));
        pane.setPannable(true); pane.setPadding(new javafx.geometry.Insets(16));
        pane.getStyleClass().add("tree");
        VBox.setVgrow(pane,Priority.ALWAYS);
        getChildren().addAll(buttons,info,pane,label("Drag to pan     /     Left = 0     /     Right = 1     /     Click a leaf to trace its code","muted"));
        render();
        Platform.runLater(()->{if(drawing.getLayoutBounds().getWidth()<2400) fit();else scale(1);});
    }

    private void render() {
        drawing.getChildren().clear();
        leaf=0;
        draw(data.header.getRoot(),"");
    }

    //place leaves in order and center each parent above its children
    private record Point(double x,double y,long count) {}
    private Point draw(HuffmanNode node,String path) {
        double y=48+path.length()*105;
        Point p;
        if(node.isLeaf()) {
            p=new Point(64+leaf++*120,y,data.frequencies[node.getValue()]);
        } else {
            Point a=draw(node.getLeft(),path+"0"), b=draw(node.getRight(),path+"1");
            p=new Point((a.x+b.x)/2,y,a.count+b.count);
            edge(p,a,path+"0");
            edge(p,b,path+"1");
        }
        boolean lit=highlight!=null && highlight.startsWith(path);
        String s=node.isLeaf()?Analysis.symbol(node.getValue())+"\n"+p.count:Long.toString(p.count);
        Label tag=label(s,lit?"lit":node.isLeaf()?"leaf":"branch");
        tag.setAlignment(javafx.geometry.Pos.CENTER);
        tag.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        tag.setPrefSize(108,54);
        tag.relocate(p.x-54,p.y-27);
        if(node.isLeaf()) {
            int i=node.getValue();
            tag.setTooltip(new Tooltip(i+"   /   "+data.codes[i]+"   /   "+p.count));
            tag.setOnMouseClicked(e->select.setValue(i+"   "+Analysis.symbol(i)));
        }
        drawing.getChildren().add(tag);
        return p;
    }
    private void edge(Point p, Point q,String path) {
        Line line=new Line(p.x,p.y+26,q.x,q.y-26);
        boolean lit=highlight!=null && highlight.startsWith(path);
        line.setStroke(Color.web(lit?"#ed7608":"#b6aba0"));
        line.setStrokeWidth(lit?4:1.6);
        Label bit=label(path.substring(path.length()-1),"bit");
        bit.relocate((p.x+q.x)/2-8,(p.y+q.y)/2-10);
        drawing.getChildren().addAll(line,bit);
    }
    private void fit() {
        var b=drawing.getLayoutBounds();
        scale(Math.min(1.15,Math.min((pane.getWidth()-35)/b.getWidth(),(pane.getHeight()-35)/b.getHeight())));
    }
    private void scale(double value) {
        zoom=Math.max(.01,Math.min(3,value));
        drawing.setScaleX(zoom);
        drawing.setScaleY(zoom);
        pane.setHvalue(.5);
        pane.setVvalue(0);
    }
}
