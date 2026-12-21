package test;

import algorithm.HuffmanTree;
import file.FileHeader;
import model.HuffmanNode;

import org.junit.jupiter.api.Test;

import java.io.*;

import static org.junit.jupiter.api.Assertions.*;

public class FileHeaderTest {

    private HuffmanNode createTree() {

        long[] frequencies = new long[256];

        frequencies['A'] = 45;
        frequencies['B'] = 13;
        frequencies['C'] = 12;
        frequencies['D'] = 16;
        frequencies['E'] = 9;
        frequencies['F'] = 5;

        HuffmanTree tree = new HuffmanTree();
        tree.buildTree(frequencies);

        return tree.getRoot();
    }

    private byte[] writeHeader(FileHeader header)
            throws IOException {

        ByteArrayOutputStream buffer = new ByteArrayOutputStream();

        DataOutputStream output = new DataOutputStream(buffer);

        header.write(output);
        output.flush();

        return buffer.toByteArray();
    }

    private FileHeader readHeader(byte[] data)
            throws IOException {

        ByteArrayInputStream buffer = new ByteArrayInputStream(data);

        DataInputStream input = new DataInputStream(buffer);

        return FileHeader.read(input);
    }

    //compare tree structure and leaf values
    private void compareTrees(HuffmanNode first, HuffmanNode second) {

        if (first == null || second == null) {
            assertSame(first, second);
            return;
        }

        assertEquals(first.isLeaf(), second.isLeaf());
        assertEquals(first.getValue(), second.getValue());

        compareTrees(first.getLeft(), second.getLeft());
        compareTrees(first.getRight(), second.getRight());
    }

    @Test
    void testNormalHeader() throws IOException {

        FileHeader header = new FileHeader(
                100, "txt", 6, createTree());

        byte[] data = writeHeader(header);

        FileHeader result = readHeader(data);

        assertEquals(100, result.getOriginalSize());
        assertEquals("txt", result.getExtension());
        assertEquals(6, result.getUniqueBytes());

        assertNotNull(result.getRoot());
    }

    @Test
    void testTreeReconstruction() throws IOException {

        HuffmanNode root = createTree();

        FileHeader header = new FileHeader(
                100, "txt", 6, root);

        FileHeader result = readHeader(writeHeader(header));

        compareTrees(root, result.getRoot());
    }

    @Test
    void testHeaderSize() throws IOException {

        FileHeader header = new FileHeader(
                100, "txt", 6, createTree());

        byte[] data = writeHeader(header);

        //17 + 3 + 8 = 28
        assertEquals(28, header.getHeaderSize());
        assertEquals(data.length, header.getHeaderSize());
    }

    @Test
    void testEmptyFile() throws IOException {

        FileHeader header = new FileHeader(
                0, "txt", 0, null);

        FileHeader result = readHeader(writeHeader(header));

        assertEquals(0, result.getOriginalSize());
        assertEquals(0, result.getUniqueBytes());

        assertNull(result.getRoot());

        assertEquals(20, result.getHeaderSize());
    }

    @Test
    void testSingleByte() throws IOException {

        HuffmanNode root = new HuffmanNode(65, 100);

        FileHeader header = new FileHeader(
                100, "txt", 1, root);

        FileHeader result = readHeader(writeHeader(header));

        assertTrue(result.getRoot().isLeaf());
        assertEquals(65, result.getRoot().getValue());

        assertEquals(22, result.getHeaderSize());
    }

    @Test
    void testAllByteValues() throws IOException {

        long[] frequencies = new long[256];

        for (int i = 0; i < 256; i++) {
            frequencies[i] = 1;
        }

        HuffmanTree tree = new HuffmanTree();
        tree.buildTree(frequencies);

        FileHeader header = new FileHeader(
                256, "bin", 256, tree.getRoot());

        byte[] data = writeHeader(header);

        FileHeader result = readHeader(data);

        assertEquals(256, result.getUniqueBytes());

        //17 + 3 + 320
        assertEquals(340, data.length);

        compareTrees(tree.getRoot(), result.getRoot());
    }

    @Test
    void testNoExtension() throws IOException {

        FileHeader header = new FileHeader(
                100, "", 6, createTree());

        FileHeader result = readHeader(writeHeader(header));

        assertEquals("", result.getExtension());
        assertEquals(25, result.getHeaderSize());
    }

    @Test
    void testLargeOriginalSize() throws IOException {

        FileHeader header = new FileHeader(
                5000000000L, "pdf", 6, createTree());

        FileHeader result = readHeader(writeHeader(header));

        assertEquals(5000000000L, result.getOriginalSize());
    }

    @Test
    void testInvalidMagic() throws IOException {

        FileHeader header = new FileHeader(
                100, "txt", 6, createTree());

        byte[] data = writeHeader(header);

        //corrupt file signature
        data[0] = 0;

        assertThrows(IOException.class,
                () -> readHeader(data));
    }

    @Test
    void testInvalidVersion() throws IOException {

        FileHeader header = new FileHeader(
                100, "txt", 6, createTree());

        byte[] data = writeHeader(header);

        data[4] = 9;

        assertThrows(IOException.class,
                () -> readHeader(data));
    }

    @Test
    void testNegativeSize() {

        FileHeader header = new FileHeader(
                -1, "txt", 6, createTree());

        assertThrows(IOException.class,
                () -> writeHeader(header));
    }

    @Test
    void testInvalidUniqueBytes() {

        FileHeader header = new FileHeader(
                1000, "txt", 257, createTree());

        assertThrows(IOException.class,
                () -> writeHeader(header));
    }

    @Test
    void testMissingTree() {

        FileHeader header = new FileHeader(
                100, "txt", 6, null);

        assertThrows(IOException.class,
                () -> writeHeader(header));
    }

    @Test
    void testIncompleteHeader() {

        byte[] data = {72, 85, 70};

        assertThrows(IOException.class,
                () -> readHeader(data));
    }

    @Test
    void testIncompleteTree() throws IOException {

        FileHeader header = new FileHeader(
                100, "txt", 6, createTree());

        byte[] data = writeHeader(header);

        //remove the last byte
        byte[] incomplete = new byte[data.length - 1];

        for (int i = 0; i < incomplete.length; i++) {
            incomplete[i] = data[i];
        }

        assertThrows(IOException.class,
                () -> readHeader(incomplete));
    }

    @Test
    void testHeaderFollowedByData() throws IOException {

        ByteArrayOutputStream buffer = new ByteArrayOutputStream();

        DataOutputStream output = new DataOutputStream(buffer);

        FileHeader header = new FileHeader(
                100, "txt", 6, createTree());

        header.write(output);

        //simulate compressed data
        output.writeByte(179);
        output.writeByte(255);

        output.flush();

        DataInputStream input = new DataInputStream(
                new ByteArrayInputStream(buffer.toByteArray()));

        FileHeader.read(input);

        //data should start immediately after the header
        assertEquals(179, input.readUnsignedByte());
        assertEquals(255, input.readUnsignedByte());
        assertEquals(-1, input.read());
    }
}