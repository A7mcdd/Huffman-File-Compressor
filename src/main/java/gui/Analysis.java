package gui;

import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.beans.property.ReadOnlyObjectWrapper;
import java.util.function.Function;
import static gui.UI.*;

class Analysis {
    static String symbol(int i) {
        return switch(i) {
            case 0 -> "NUL";
            case 9 -> "TAB";
            case 10 -> "LF";
            case 13 -> "CR";
            case 32 -> "SPACE";
            default -> i > 32 && i < 127 ? Character.toString(i) : fmt("0x%02X", i);
        };
    }

    private static <T> void column(TableView<Integer> table,String title,int width,Function<Integer,T> value) {
        TableColumn<Integer,T> col = new TableColumn<>(title);
        col.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(value.apply(cell.getValue())));
        col.setPrefWidth(width);
        table.getColumns().add(col);
    }

    static Node table(Report r) {
        TableView<Integer> table = new TableView<>();
        column(table,"Byte",65,i->i);
        column(table,"Hex",65,i->fmt("%02X",i));
        column(table,"Symbol",88,Analysis::symbol);
        column(table,"Frequency",125,i->r.frequencies[i]);
        int longest=0;
        for (String s:r.codes) if(s!=null) longest=Math.max(longest,s.length());
        column(table,"Huffman code",Math.max(180,longest*11+20),i->r.codes[i]);
        column(table,"Bits",66,i->r.codes[i].length());
        column(table,"Total bits",130,i->r.frequencies[i]*r.codes[i].length());
        TextField search = new TextField();
        search.setPromptText("Find byte, symbol or 0xFF");
        search.setPrefWidth(255);
        Runnable update = () -> {
            table.getItems().clear();
            String q=search.getText().trim();
            for(int i=0;i<256;i++) {
                if (r.codes[i]!=null && (q.isEmpty() || Integer.toString(i).equals(q) ||
                        symbol(i).equalsIgnoreCase(q) || fmt("0x%02X",i).equalsIgnoreCase(q)))
                    table.getItems().add(i);
            }
            table.sort();
        };
        search.textProperty().addListener((o,a,b)->update.run());
        update.run();
        table.setPlaceholder(label("No matching bytes","muted"));
        VBox.setVgrow(table,Priority.ALWAYS);
        return card(row(label(r.header.getUniqueBytes()+" distinct bytes","heading"),space(),search),table);
    }

    static Node header(Report r) {
        var h = r.header;
        int ext = h.getExtension().getBytes(java.nio.charset.StandardCharsets.UTF_8).length;
        Label meta = label(fmt("HUFF   /   Version %d     •     %,d original bytes     •     %d symbols",
                r.raw[4]&255,h.getOriginalSize(),h.getUniqueBytes()),"heading");
        Label desc = label(fmt("Extension   %s   (%d B)       Fixed fields   17 B       Preorder tree   %d B       Header   %d B",
                ext==0?"None":h.getExtension(),ext,h.getHeaderSize()-17-ext,h.getHeaderSize()),"strong");
        desc.setWrapText(true);
        TextArea raw = new TextArea();
        raw.setEditable(false);
        raw.setPrefRowCount(13);
        raw.getStyleClass().add("mono");
        Button hex = button("Hex","outline",()->raw.setText(dump(r.raw,false)));
        Button bin = button("Binary","outline",()->raw.setText(dump(r.raw,true)));
        hex.fire();
        TextArea codes = new TextArea();
        codes.setEditable(false);
        codes.setPrefRowCount(5);
        codes.getStyleClass().add("mono");
        StringBuilder text = new StringBuilder();
        for (int i=0;i<256;i++) if(r.codes[i]!=null)
            text.append(fmt("%02X    %-6s   %s%n",i,symbol(i),r.codes[i]));
        codes.setText(text.toString());
        return scroll(card(meta,desc,row(label("Header bytes","heading"),space(),hex,bin),raw,
            label("Huffman codes from the stored tree","heading"),
            label("Preorder markers     0 = branch     1 = leaf followed by 8 bits","muted"),codes));
    }

    private static String dump(byte[] bytes,boolean binary) {
        StringBuilder text = new StringBuilder();
        for(int i=0;i<bytes.length;i++) {
            if(i%(binary?6:16)==0) text.append(fmt("%s%04X    ",i==0?"":"\n",i));
            int n=bytes[i]&255;
            text.append(binary ? Integer.toBinaryString(n+256).substring(1) : fmt("%02X",n)).append(" ");
        }
        return text.toString();
    }
}
