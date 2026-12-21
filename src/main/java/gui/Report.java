package gui;

import algorithm.*;
import file.FileHeader;
import model.*;
import java.io.*;
import java.nio.file.Files;

class Report {
    FileHeader header;
    long[] frequencies;
    String[] codes;
    long compressed;
    double ms;
    byte[] raw;

    static Report process(File input, File output, boolean extract) throws IOException {
        Report r = new Report();
        if (extract) {
            HuffmanDecompressor decoder = new HuffmanDecompressor();
            r.header = decoder.readHeader(input);
            long start = System.nanoTime();
            decoder.decompress(input, output);
            r.ms = (System.nanoTime() - start) / 1e6;
            r.compressed = input.length();
            //the header stores tree paths but no frequencies
            FrequencyCounter counter = new FrequencyCounter();
            counter.count(output);
            r.frequencies = counter.getFrequencies();
            r.codes = new String[256];
            readCodes(r.header.getRoot(), "", r.codes);
        } else {
            CompressionResult result = new HuffmanCompressor().compress(input, output);
            r.header = result.getHeader();
            r.frequencies = result.getFrequencies();
            r.codes = result.getCodes();
            r.ms = result.getProcessingTimeMs();
            r.compressed = result.getCompressedSize();
        }
        try (InputStream in = Files.newInputStream((extract ? input : output).toPath())) {
            r.raw = in.readNBytes((int) r.header.getHeaderSize());
        }
        return r;
    }

    //follow the stored paths even when frequencies are tied
    private static void readCodes(HuffmanNode node, String path, String[] codes) {
        if (node == null) return;
        if (node.isLeaf()) {
            codes[node.getValue()] = path.isEmpty() ? "0" : path;
            return;
        }
        readCodes(node.getLeft(), path+"0", codes);
        readCodes(node.getRight(), path+"1", codes);
    }
}
