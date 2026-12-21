package test;

import algorithm.HuffmanCompressor;
import file.FileHeader;
import model.CompressionResult;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class HuffmanCompressorTest {

    private HuffmanCompressor compressor;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        compressor = new HuffmanCompressor();
    }

    private File createFile(String name, byte[] data)
            throws IOException {

        Path path = tempDir.resolve(name);
        Files.write(path, data);

        return path.toFile();
    }

    private File getOutput() {
        return tempDir.resolve("compressed.huff").toFile();
    }

    @Test
    void testNormalCompression() throws IOException {

        File input = createFile("normal.txt",
                new byte[]{65, 65, 65, 65, 65, 66, 66, 67});

        File output = getOutput();

        CompressionResult result =
                compressor.compress(input, output);

        assertTrue(output.exists());
        assertNotNull(result);

        assertEquals(8, result.getOriginalSize());
        assertEquals(3, result.getUniqueBytes());
        assertEquals(output.length(), result.getCompressedSize());

        assertEquals(5, result.getFrequencies()[65]);
        assertEquals(2, result.getFrequencies()[66]);
        assertEquals(1, result.getFrequencies()[67]);
    }

    @Test
    void testEmptyFile() throws IOException {

        File input = createFile("empty.txt", new byte[0]);

        CompressionResult result =
                compressor.compress(input, getOutput());

        assertEquals(0, result.getOriginalSize());
        assertEquals(0, result.getUniqueBytes());
        assertEquals(0, result.getDataSize());

        //17 + 3
        assertEquals(20, result.getCompressedSize());

        assertNull(result.getRoot());
    }

    @Test
    void testSingleByte() throws IOException {

        File input = createFile("single.txt",
                new byte[]{65});

        CompressionResult result =
                compressor.compress(input, getOutput());

        assertEquals(1, result.getUniqueBytes());
        assertEquals("0", result.getCodes()[65]);

        assertEquals(22, result.getHeaderSize());
        assertEquals(1, result.getDataSize());
        assertEquals(23, result.getCompressedSize());
    }

    @Test
    void testRepeatedByte() throws IOException {

        byte[] data = new byte[8000];

        for (int i = 0; i < data.length; i++) {
            data[i] = 65;
        }

        File input = createFile("repeat.txt", data);

        CompressionResult result =
                compressor.compress(input, getOutput());

        assertEquals(8000, result.getOriginalSize());
        assertEquals(1, result.getUniqueBytes());

        //8000 bits = 1000 bytes
        assertEquals(1000, result.getDataSize());
        assertEquals(1022, result.getCompressedSize());

        assertTrue(result.getSpaceSaving() > 0);
    }

    @Test
    void testAllByteValues() throws IOException {

        byte[] data = new byte[256];

        for (int i = 0; i < 256; i++) {
            data[i] = (byte) i;
        }

        File input = createFile("all.bin", data);

        CompressionResult result =
                compressor.compress(input, getOutput());

        assertEquals(256, result.getUniqueBytes());
        assertEquals(256, result.getDataSize());
        assertEquals(340, result.getHeaderSize());

        assertEquals(596, result.getCompressedSize());

        assertTrue(result.getSpaceSaving() < 0);
    }

    @Test
    void testLargeFile() throws IOException {

        byte[] data = new byte[1000000];

        for (int i = 0; i < data.length; i++) {
            data[i] = (byte) (i % 2);
        }

        File input = createFile("large.bin", data);

        CompressionResult result =
                compressor.compress(input, getOutput());

        assertEquals(1000000, result.getOriginalSize());
        assertEquals(2, result.getUniqueBytes());

        assertEquals(500000, result.getFrequencies()[0]);
        assertEquals(500000, result.getFrequencies()[1]);

        //one bit per byte
        assertEquals(125000, result.getDataSize());
        assertEquals(125023, result.getCompressedSize());
    }

    @Test
    void testHeaderInformation() throws IOException {

        File input = createFile("lecture.pdf",
                new byte[]{10, 20, 30, 40});

        File output = getOutput();

        compressor.compress(input, output);

        try (DataInputStream reader = new DataInputStream(
                new FileInputStream(output))) {

            FileHeader header = FileHeader.read(reader);

            assertEquals("pdf", header.getExtension());
            assertEquals(4, header.getOriginalSize());
            assertEquals(4, header.getUniqueBytes());

            assertNotNull(header.getRoot());
        }
    }

    @Test
    void testEncodedBits() throws IOException {

        //AAAAABBC
        File input = createFile("bits.txt",
                new byte[]{65, 65, 65, 65, 65, 66, 66, 67});

        File output = getOutput();

        CompressionResult result =
                compressor.compress(input, output);

        assertEquals("1", result.getCodes()[65]);
        assertEquals("01", result.getCodes()[66]);
        assertEquals("00", result.getCodes()[67]);

        try (DataInputStream reader = new DataInputStream(
                new FileInputStream(output))) {

            FileHeader.read(reader);

            //11111010 10000000
            assertEquals(250, reader.readUnsignedByte());
            assertEquals(128, reader.readUnsignedByte());

            assertEquals(-1, reader.read());
        }
    }

    @Test
    void testNoExtension() throws IOException {

        File input = createFile("README",
                new byte[]{65, 66, 67});

        CompressionResult result =
                compressor.compress(input, getOutput());

        assertEquals("", result.getHeader().getExtension());
    }

    @Test
    void testMultipleDots() throws IOException {

        File input = createFile("lecture.final.version.pdf",
                new byte[]{65, 66});

        CompressionResult result =
                compressor.compress(input, getOutput());

        assertEquals("pdf", result.getHeader().getExtension());
    }

    @Test
    void testInvalidInput() {

        File input = tempDir.resolve("missing.txt").toFile();

        assertThrows(IOException.class,
                () -> compressor.compress(input, getOutput()));
    }

    @Test
    void testNullInput() {

        assertThrows(IllegalArgumentException.class,
                () -> compressor.compress(null, getOutput()));
    }

    @Test
    void testNullOutput() throws IOException {

        File input = createFile("test.txt", new byte[]{65});

        assertThrows(IllegalArgumentException.class,
                () -> compressor.compress(input, null));
    }

    @Test
    void testSameFile() throws IOException {

        File input = createFile("test.txt",
                new byte[]{65, 66, 67});

        assertThrows(IOException.class,
                () -> compressor.compress(input, input));

        //original file should remain unchanged
        assertEquals(3, input.length());
    }

    @Test
    void testExistingOutput() throws IOException {

        File input = createFile("input.txt",
                new byte[]{65, 66});

        File output = createFile("compressed.huff",
                new byte[]{10, 20, 30});

        assertThrows(IOException.class,
                () -> compressor.compress(input, output));

        assertArrayEquals(new byte[]{10, 20, 30},
                Files.readAllBytes(output.toPath()));
    }

    @Test
    void testDirectory() {

        assertThrows(IOException.class,
                () -> compressor.compress(tempDir.toFile(), getOutput()));
    }

    @Test
    void testOriginalFilePreserved() throws IOException {

        byte[] original = {65, 66, 67, 68, 69};

        File input = createFile("original.txt", original);

        compressor.compress(input, getOutput());

        byte[] after = Files.readAllBytes(input.toPath());

        assertArrayEquals(original, after);
    }

    @Test
    void testCompressionStatistics() throws IOException {

        File input = createFile("stats.txt",
                new byte[]{65, 65, 65, 65, 65, 66, 66, 67});

        CompressionResult result =
                compressor.compress(input, getOutput());

        //17 + 3 + 4
        assertEquals(24, result.getHeaderSize());

        assertEquals(2, result.getDataSize());
        assertEquals(26, result.getCompressedSize());

        assertEquals(-18, result.getSavedBytes());

        assertEquals(8.0 / 26,
                result.getCompressionRatio(), 0.0001);

        assertEquals(-225.0,
                result.getSpaceSaving(), 0.0001);

        assertTrue(result.getProcessingTime() >= 0);
    }
}
