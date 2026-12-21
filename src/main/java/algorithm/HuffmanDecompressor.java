package algorithm;

import file.BitInputStream;
import file.FileHeader;
import model.HuffmanNode;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;

public class HuffmanDecompressor {

    private void validateFiles(File input, File output) throws IOException {
        if (input == null || output == null)throw new IllegalArgumentException("invalid files");
        if (!input.isFile())throw new IOException("input file does not exist");
        if (!input.canRead())throw new IOException("cannot read input file");

        //prevent overwriting the compressed file
        if (input.getCanonicalFile().equals(output.getCanonicalFile()))throw new IOException("input and output must be different");
        if (output.exists())throw new IOException("output file already exists");
    }

    //time: O(k + e), space: O(k + e)
    public FileHeader readHeader(File input) throws IOException {
        if (input == null || !input.isFile())throw new IOException("invalid input file");

        try (DataInputStream dataIn = new DataInputStream(new BufferedInputStream(new FileInputStream(input)))) {
            return FileHeader.read(dataIn);
        }
    }

    //time: O(h), space: O(1)
    private int decodeByte(BitInputStream reader, HuffmanNode root)throws IOException {
        HuffmanNode current = root;

        //move until reaching a leaf
        while (!current.isLeaf()) {
            int bit = reader.readBit();
            if (bit == -1)throw new EOFException("incomplete compressed data");

            //0 -> left, 1 -> right
            if (bit == 0)
                current = current.getLeft();
            else
                current = current.getRight();
        }

        return current.getValue();
    }

    //time: O(n), space: O(1)
    private void decodeSingleByte(BitInputStream reader, OutputStream output,int value, long size)throws IOException {
        for (long i = 0; i < size; i++) {
            int bit = reader.readBit();
            if (bit == -1)throw new EOFException("incomplete compressed data");

            //single byte code must be 0
            if (bit != 0)throw new IOException("invalid single byte code");
            output.write(value);
        }
    }

    //time: O(n + b), space: O(1)
    private void decodeFile(BitInputStream reader, OutputStream output,HuffmanNode root, long size)throws IOException {

        //empty file
        if (size == 0) return;

        //single unique byte
        if (root.isLeaf()) {decodeSingleByte(reader, output, root.getValue(), size);
            return;
        }

        //decode original bytes
        for (long i = 0; i < size; i++) {
            int value = decodeByte(reader, root);
            output.write(value);
        }
    }

    private void validatePadding(BitInputStream reader) throws IOException {
        int count = 0;
        int bit;

        //remaining bits must be zero
        while ((bit = reader.readBit()) != -1) {
            if (bit != 0 || count >= 7)throw new IOException("invalid padding or extra data");
            count++;
        }
    }

    //time: O(n), space: O(1) for fixed byte alphabet
    public File decompress(File input, File output)throws IOException {
        validateFiles(input, output);
        //create temporary file
        Path temp = Files.createTempFile(output.getAbsoluteFile().getParentFile().toPath(), "huff-", ".tmp");

        try {
            try (DataInputStream dataIn = new DataInputStream(new BufferedInputStream(new FileInputStream(input)));
                 BufferedOutputStream dataOut = new BufferedOutputStream(new FileOutputStream(temp.toFile()))) {

                //read header and rebuild tree
                FileHeader header = FileHeader.read(dataIn);
                BitInputStream reader = new BitInputStream(dataIn);

                //restore original bytes
                decodeFile(reader, dataOut, header.getRoot(), header.getOriginalSize());
                validatePadding(reader);
            }

            //save restored file
            Files.move(temp, output.toPath());

        } finally {
            Files.deleteIfExists(temp);
        }

        return output;
    }
}