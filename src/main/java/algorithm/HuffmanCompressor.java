package algorithm;

import file.BitOutputStream;
import file.FileHeader;
import model.CompressionResult;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;

public class HuffmanCompressor {

    private void validateFiles(File input, File output) throws IOException {
        if (input == null || output == null) throw new IllegalArgumentException("invalid files");

        if (!input.isFile()) throw new IOException("input file does not exist");

        if (!input.canRead()) throw new IOException("cannot read input file");

        //prevent overwriting the original file
        if (input.getCanonicalFile().equals(output.getCanonicalFile())) throw new IOException("input and output must be different");

        if (output.exists()) throw new IOException("output file already exists");
    }

    private String getExtension(File file) {
        String name = file.getName();

        //find the last dot
        int index = name.lastIndexOf('.');
        if (index <= 0 || index == name.length() - 1) return "";

        return name.substring(index + 1);
    }

    //time: O(n + b), space: O(1)
    private void encodeFile(File input, BitOutputStream writer,String[] codes) throws IOException {

        try (BufferedInputStream reader = new BufferedInputStream(new FileInputStream(input))) {

            byte[] buffer = new byte[8192];
            int bytesRead;

            while ((bytesRead = reader.read(buffer)) != -1) {
                for (int i = 0; i < bytesRead; i++) {
                    //convert signed byte to 0-255
                    int value = buffer[i] & 0xFF;
                    //write the huffman code
                    writer.writeCode(codes[value]);
                }
            }
        }
    }

    //time: O(n + b + k + e), space: O(h + e)
    private void writeCompressedFile(File input, File output,FileHeader header, String[] codes)throws IOException {

        try (DataOutputStream dataOut = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(output)))) {
            //write header first
            header.write(dataOut);
            BitOutputStream writer = new BitOutputStream(dataOut);

            //encode original data
            encodeFile(input, writer, codes);

            //write remaining bits
            writer.finish();
        }
    }

    //time: O(n), space: O(1) for fixed byte alphabet
    public CompressionResult compress(File input, File output)throws IOException {

        validateFiles(input, output);
        long start = System.nanoTime();

        //count byte frequencies
        FrequencyCounter counter = new FrequencyCounter();
        counter.count(input);
        long[] frequencies = counter.getFrequencies();

        //build huffman tree
        HuffmanTree tree = new HuffmanTree();
        tree.buildTree(frequencies);
        tree.generateCodes();
        String[] codes = tree.getCodes();

        //create file header
        FileHeader header = new FileHeader(counter.getTotalBytes(),getExtension(input),counter.getUniqueBytes(),tree.getRoot());

        //create temporary file
        Path temp = Files.createTempFile(output.getAbsoluteFile().getParentFile().toPath(),"huff-", ".tmp");
        long compressedSize;

        try {
            writeCompressedFile(input, temp.toFile(), header, codes);
            compressedSize = Files.size(temp);
            //save the final file
            Files.move(temp, output.toPath());

        } finally {
            Files.deleteIfExists(temp);
        }

        long processingTime = System.nanoTime() - start;

        //return compression results
        return new CompressionResult(header, frequencies, codes, output, compressedSize, processingTime);
    }
}