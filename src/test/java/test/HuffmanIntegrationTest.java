package test;

import algorithm.HuffmanCompressor;
import algorithm.HuffmanDecompressor;
import file.FileHeader;
import model.CompressionResult;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

public class HuffmanIntegrationTest {

    private HuffmanCompressor compressor;
    private HuffmanDecompressor decompressor;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        compressor = new HuffmanCompressor();
        decompressor = new HuffmanDecompressor();
    }

    private File createFile(String name, byte[] data)
            throws IOException {

        Path path = tempDir.resolve(name);

        Files.write(path, data);

        return path.toFile();
    }

    private CompressionResult checkRoundTrip(File original)
            throws IOException {

        File compressed = tempDir.resolve(
                original.getName() + ".huff").toFile();

        File restored = tempDir.resolve(
                "restored_" + original.getName()).toFile();

        //compress
        CompressionResult result =
                compressor.compress(original, compressed);

        assertTrue(compressed.exists());

        //decompress
        decompressor.decompress(compressed, restored);

        assertTrue(restored.exists());

        //compare file sizes
        assertEquals(original.length(), restored.length());

        //compare every byte
        long mismatch = Files.mismatch(
                original.toPath(), restored.toPath());

        assertEquals(-1L, mismatch,
                "different byte at index " + mismatch);

        //check compression statistics
        assertEquals(original.length(), result.getOriginalSize());

        assertEquals(compressed.length(), result.getCompressedSize());

        assertEquals(result.getCompressedSize(),
                result.getHeaderSize() + result.getDataSize());

        return result;
    }

    @Test
    void testEnglishText() throws IOException {

        String text = "Huffman Coding is a lossless compression algorithm.";

        File file = createFile("english.txt",
                text.getBytes(StandardCharsets.UTF_8));

        checkRoundTrip(file);
    }

    @Test
    void testArabicText() throws IOException {

        String text = "جامعة بيرزيت - علم الحاسوب - تصميم وتحليل الخوارزميات";

        File file = createFile("arabic.txt",
                text.getBytes(StandardCharsets.UTF_8));

        checkRoundTrip(file);
    }

    @Test
    void testMixedLanguages() throws IOException {

        String text = "Hello Ahmad! مرحبا أحمد 12345 😀 中文";

        File file = createFile("mixed.txt",
                text.getBytes(StandardCharsets.UTF_8));

        checkRoundTrip(file);
    }

    @Test
    void testEmptyFile() throws IOException {

        File file = createFile("empty.txt", new byte[0]);

        CompressionResult result = checkRoundTrip(file);

        assertEquals(0, result.getOriginalSize());
        assertEquals(0, result.getDataSize());
        assertEquals(0, result.getUniqueBytes());

        assertEquals(20, result.getHeaderSize());
    }

    @Test
    void testSingleByte() throws IOException {

        File file = createFile("single.bin",
                new byte[]{(byte) 255});

        CompressionResult result = checkRoundTrip(file);

        assertEquals(1, result.getUniqueBytes());
        assertEquals("0", result.getCodes()[255]);
        assertEquals(1, result.getDataSize());
    }

    @Test
    void testRepeatedByte() throws IOException {

        byte[] data = new byte[100000];

        for (int i = 0; i < data.length; i++) {
            data[i] = 65;
        }

        File file = createFile("repeated.txt", data);

        CompressionResult result = checkRoundTrip(file);

        assertEquals(1, result.getUniqueBytes());
        assertEquals(12500, result.getDataSize());

        assertTrue(result.getSpaceSaving() > 80);
    }

    @Test
    void testAllByteValues() throws IOException {

        byte[] data = new byte[256];

        for (int i = 0; i < 256; i++) {
            data[i] = (byte) i;
        }

        File file = createFile("all.bin", data);

        CompressionResult result = checkRoundTrip(file);

        assertEquals(256, result.getUniqueBytes());
        assertEquals(256, result.getDataSize());
        assertEquals(340, result.getHeaderSize());
    }

    @Test
    void testEqualFrequencies() throws IOException {

        byte[] data = new byte[4000];

        for (int i = 0; i < data.length; i++) {
            data[i] = (byte) (i % 4);
        }

        File file = createFile("equal.bin", data);

        CompressionResult result = checkRoundTrip(file);

        assertEquals(4, result.getUniqueBytes());

        //4 symbols -> 2 bits each
        assertEquals(1000, result.getDataSize());
    }

    @Test
    void testRandomData() throws IOException {

        byte[] data = new byte[100000];

        //fixed seed for repeatable results
        Random random = new Random(42);

        random.nextBytes(data);

        File file = createFile("random.bin", data);

        checkRoundTrip(file);
    }

    @Test
    void testBelowBufferSize() throws IOException {

        byte[] data = new byte[8191];

        new Random(1).nextBytes(data);

        File file = createFile("below.bin", data);

        checkRoundTrip(file);
    }

    @Test
    void testExactBufferSize() throws IOException {

        byte[] data = new byte[8192];

        new Random(2).nextBytes(data);

        File file = createFile("exact.bin", data);

        checkRoundTrip(file);
    }

    @Test
    void testAboveBufferSize() throws IOException {

        byte[] data = new byte[8193];

        new Random(3).nextBytes(data);

        File file = createFile("above.bin", data);

        checkRoundTrip(file);
    }

    @Test
    void testAllPaddingLengths() throws IOException {

        for (int size = 1; size <= 16; size++) {

            byte[] data = new byte[size];

            for (int i = 0; i < size; i++) {
                data[i] = 65;
            }

            File file = createFile(
                    "padding" + size + ".bin", data);

            CompressionResult result = checkRoundTrip(file);

            //one bit per byte
            assertEquals((size + 7) / 8,
                    result.getDataSize());
        }
    }

    @Test
    void testNoExtension() throws IOException {

        File file = createFile("README",
                new byte[]{10, 20, 30, 40});

        CompressionResult result = checkRoundTrip(file);

        assertEquals("", result.getHeader().getExtension());
    }

    @Test
    void testMultipleDots() throws IOException {

        File file = createFile("project.final.version.txt",
                new byte[]{65, 66, 67});

        CompressionResult result = checkRoundTrip(file);

        assertEquals("txt", result.getHeader().getExtension());
    }

    @Test
    void testLectureExample() throws IOException {

        int[] frequencies = {45, 13, 12, 16, 9, 5};

        byte[] data = new byte[100];

        int index = 0;

        //create the lecture example
        for (int i = 0; i < frequencies.length; i++) {

            for (int j = 0; j < frequencies[i]; j++) {
                data[index++] = (byte) ('A' + i);
            }
        }

        File file = createFile("lecture.txt", data);

        CompressionResult result = checkRoundTrip(file);

        assertEquals(100, result.getOriginalSize());
        assertEquals(6, result.getUniqueBytes());

        //224 bits = 28 bytes
        assertEquals(28, result.getDataSize());

        assertEquals(28, result.getHeaderSize());
        assertEquals(56, result.getCompressedSize());

        assertEquals(44.0, result.getSpaceSaving(), 0.0001);
    }

    @Test
    void testLargeFile() throws IOException {

        File file = tempDir.resolve("large.bin").toFile();

        byte[] buffer = new byte[8192];

        Random random = new Random(42);

        //create 10 MB without loading the whole file
        try (BufferedOutputStream output = new BufferedOutputStream(
                new FileOutputStream(file))) {

            for (int i = 0; i < 1280; i++) {

                random.nextBytes(buffer);

                output.write(buffer);
            }
        }

        CompressionResult result = checkRoundTrip(file);

        assertEquals(10485760L, result.getOriginalSize());
    }

    @Test
    void testMultipleOperations() throws IOException {

        for (int i = 1; i <= 10; i++) {

            byte[] data = new byte[i * 1000];

            new Random(i).nextBytes(data);

            File file = createFile(
                    "file" + i + ".bin", data);

            checkRoundTrip(file);
        }
    }

    @Test
    void testIndependentDecompression() throws IOException {

        File original = createFile("original.txt",
                "Birzeit University".getBytes(StandardCharsets.UTF_8));

        File compressed = tempDir.resolve(
                "compressed.huff").toFile();

        File restored = tempDir.resolve(
                "restored.txt").toFile();

        compressor.compress(original, compressed);

        //use a completely new object
        HuffmanDecompressor newDecompressor =
                new HuffmanDecompressor();

        newDecompressor.decompress(compressed, restored);

        assertEquals(-1L, Files.mismatch(
                original.toPath(), restored.toPath()));
    }

    @Test
    void testStoredHeader() throws IOException {

        File original = createFile("document.pdf",
                new byte[]{65, 65, 66, 67, 68});

        File compressed = tempDir.resolve(
                "document.huff").toFile();

        CompressionResult result =
                compressor.compress(original, compressed);

        FileHeader header = decompressor.readHeader(compressed);

        assertEquals(result.getOriginalSize(),
                header.getOriginalSize());

        assertEquals(result.getUniqueBytes(),
                header.getUniqueBytes());

        assertEquals(result.getHeaderSize(),
                header.getHeaderSize());

        assertEquals("pdf", header.getExtension());
    }

    @Test
    void testCorruptedFile() throws IOException {

        File original = createFile("original.txt",
                new byte[]{65, 66, 67, 68});

        File compressed = tempDir.resolve(
                "corrupted.huff").toFile();

        File restored = tempDir.resolve(
                "restored.txt").toFile();

        compressor.compress(original, compressed);

        //corrupt the magic number
        try (RandomAccessFile file =
                     new RandomAccessFile(compressed, "rw")) {

            file.seek(0);
            file.writeByte(0);
        }

        assertThrows(IOException.class,
                () -> decompressor.decompress(compressed, restored));

        assertFalse(restored.exists());
    }

    @Test
    void testTruncatedFile() throws IOException {

        byte[] data = new byte[10000];

        new Random(42).nextBytes(data);

        File original = createFile("original.bin", data);

        File compressed = tempDir.resolve(
                "truncated.huff").toFile();

        File restored = tempDir.resolve(
                "restored.bin").toFile();

        compressor.compress(original, compressed);

        //remove the last 10 bytes
        try (RandomAccessFile file =
                     new RandomAccessFile(compressed, "rw")) {

            file.setLength(file.length() - 10);
        }

        assertThrows(IOException.class,
                () -> decompressor.decompress(compressed, restored));

        assertFalse(restored.exists());
    }
}