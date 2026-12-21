package test;

import algorithm.FrequencyCounter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class FrequencyCounterTest {

    private FrequencyCounter counter;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        counter = new FrequencyCounter();
    }

    private File createFile(String name, byte[] data) throws IOException {
        Path path = tempDir.resolve(name);
        Files.write(path, data);
        return path.toFile();
    }

    @Test
    void testNormalFile() throws IOException {
        File file = createFile("normal.txt",
                new byte[]{65, 65, 65, 66, 66, 67});

        counter.count(file);

        long[] frequencies = counter.getFrequencies();

        assertEquals(3, frequencies[65]);
        assertEquals(2, frequencies[66]);
        assertEquals(1, frequencies[67]);

        assertEquals(6, counter.getTotalBytes());
        assertEquals(3, counter.getUniqueBytes());
    }

    @Test
    void testEmptyFile() throws IOException {
        File file = createFile("empty.txt", new byte[0]);

        counter.count(file);

        assertEquals(0, counter.getTotalBytes());
        assertEquals(0, counter.getUniqueBytes());

        assertArrayEquals(new long[256], counter.getFrequencies());
    }

    @Test
    void testSingleByte() throws IOException {
        File file = createFile("single.bin", new byte[]{65});

        counter.count(file);

        assertEquals(1, counter.getTotalBytes());
        assertEquals(1, counter.getUniqueBytes());
        assertEquals(1, counter.getFrequencies()[65]);
    }

    @Test
    void testRepeatedByte() throws IOException {
        File file = createFile("repeated.txt",
                new byte[]{65, 65, 65, 65, 65});

        counter.count(file);

        assertEquals(5, counter.getTotalBytes());
        assertEquals(1, counter.getUniqueBytes());
        assertEquals(5, counter.getFrequencies()[65]);
    }

    @Test
    void testNegativeBytes() throws IOException {
        File file = createFile("negative.bin",
                new byte[]{-1, -128, -56, -1});

        counter.count(file);

        long[] frequencies = counter.getFrequencies();

        assertEquals(2, frequencies[255]);
        assertEquals(1, frequencies[128]);
        assertEquals(1, frequencies[200]);

        assertEquals(4, counter.getTotalBytes());
        assertEquals(3, counter.getUniqueBytes());
    }

    @Test
    void testAllByteValues() throws IOException {
        byte[] data = new byte[256];

        for (int i = 0; i < 256; i++) {
            data[i] = (byte) i;
        }

        File file = createFile("all.bin", data);

        counter.count(file);

        long[] frequencies = counter.getFrequencies();

        assertEquals(256, counter.getTotalBytes());
        assertEquals(256, counter.getUniqueBytes());

        for (int i = 0; i < 256; i++) {
            assertEquals(1, frequencies[i]);
        }
    }

    @Test
    void testMultipleBuffers() throws IOException {
        byte[] data = new byte[20000];

        for (int i = 0; i < data.length; i++) {
            data[i] = 65;
        }

        File file = createFile("large.bin", data);

        counter.count(file);

        assertEquals(20000, counter.getTotalBytes());
        assertEquals(20000, counter.getFrequencies()[65]);
        assertEquals(1, counter.getUniqueBytes());
    }

    @Test
    void testExactBufferSize() throws IOException {
        byte[] data = new byte[8192];

        File file = createFile("buffer.bin", data);

        counter.count(file);

        assertEquals(8192, counter.getTotalBytes());
        assertEquals(8192, counter.getFrequencies()[0]);
        assertEquals(1, counter.getUniqueBytes());
    }

    @Test
    void testResetCounter() throws IOException {
        File first = createFile("first.txt",
                new byte[]{65, 65, 66});

        File second = createFile("second.txt",
                new byte[]{67, 67});

        counter.count(first);
        counter.count(second);

        long[] frequencies = counter.getFrequencies();

        assertEquals(0, frequencies[65]);
        assertEquals(0, frequencies[66]);
        assertEquals(2, frequencies[67]);

        assertEquals(2, counter.getTotalBytes());
        assertEquals(1, counter.getUniqueBytes());
    }

    @Test
    void testInvalidFile() {
        File file = tempDir.resolve("missing.txt").toFile();

        assertThrows(IllegalArgumentException.class,
                () -> counter.count(file));
    }

    @Test
    void testNullFile() {
        assertThrows(IllegalArgumentException.class,
                () -> counter.count(null));
    }

    @Test
    void testDirectory() {
        assertThrows(IllegalArgumentException.class,
                () -> counter.count(tempDir.toFile()));
    }

    @Test
    void testFrequenciesCopy() throws IOException {
        File file = createFile("copy.txt",
                new byte[]{65, 65});

        counter.count(file);

        long[] frequencies = counter.getFrequencies();
        frequencies[65] = 100;

        assertEquals(2, counter.getFrequencies()[65]);
    }
}