package test;

import file.FileHeader;
import model.CompressionResult;
import model.HuffmanNode;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;

import static org.junit.jupiter.api.Assertions.*;

public class CompressionResultTest {

    private CompressionResult result;
    private FileHeader header;
    private HuffmanNode root;

    private long[] frequencies;
    private String[] codes;
    private File outputFile;

    @BeforeEach
    void setUp() {

        frequencies = new long[256];
        codes = new String[256];

        frequencies['A'] = 1000;
        codes['A'] = "0";

        root = new HuffmanNode('A', 1000);

        header = new FileHeader(1000, "txt", 1, root);

        outputFile = new File("test.huff");

        result = new CompressionResult(
                header, frequencies, codes,
                outputFile, 600, 5000000L);
    }

    @Test
    void testOriginalSize() {
        assertEquals(1000, result.getOriginalSize());
    }

    @Test
    void testCompressedSize() {
        assertEquals(600, result.getCompressedSize());
    }

    @Test
    void testCompressionRatio() {

        CompressionResult r = new CompressionResult(
                header, frequencies, codes,
                outputFile, 500, 0);

        assertEquals(2.0, r.getCompressionRatio(), 0.0001);
    }

    @Test
    void testDecimalRatio() {
        assertEquals(1.6666667,
                result.getCompressionRatio(), 0.0001);
    }

    @Test
    void testSpaceSaving() {
        assertEquals(40.0, result.getSpaceSaving(), 0.0001);
    }

    @Test
    void testSavedBytes() {
        assertEquals(400, result.getSavedBytes());
    }

    @Test
    void testHeaderSize() {

        //17 + 3 + 2
        assertEquals(22, result.getHeaderSize());
    }

    @Test
    void testDataSize() {

        //600 - 22
        assertEquals(578, result.getDataSize());
    }

    @Test
    void testProcessingTime() {
        assertEquals(5000000L, result.getProcessingTime());
        assertEquals(5.0, result.getProcessingTimeMs(), 0.0001);
    }

    @Test
    void testFileSizeIncrease() {

        CompressionResult r = new CompressionResult(
                header, frequencies, codes,
                outputFile, 1200, 0);

        assertEquals(-200, r.getSavedBytes());
        assertEquals(-20.0, r.getSpaceSaving(), 0.0001);
        assertEquals(0.8333333, r.getCompressionRatio(), 0.0001);
    }

    @Test
    void testEqualSizes() {

        CompressionResult r = new CompressionResult(
                header, frequencies, codes,
                outputFile, 1000, 0);

        assertEquals(0, r.getSavedBytes());
        assertEquals(0.0, r.getSpaceSaving(), 0.0001);
        assertEquals(1.0, r.getCompressionRatio(), 0.0001);
    }

    @Test
    void testEmptyFile() {

        FileHeader emptyHeader = new FileHeader(
                0, "txt", 0, null);

        CompressionResult r = new CompressionResult(
                emptyHeader, new long[256], new String[256],
                outputFile, 20, 0);

        assertEquals(0, r.getOriginalSize());
        assertEquals(0, r.getDataSize());
        assertEquals(-20, r.getSavedBytes());

        assertEquals(0.0, r.getSpaceSaving());
        assertEquals(0.0, r.getCompressionRatio());
    }

    @Test
    void testZeroCompressedSize() {

        CompressionResult r = new CompressionResult(
                header, frequencies, codes,
                outputFile, 0, 0);

        //avoid division by zero
        assertEquals(0.0, r.getCompressionRatio());
    }

    @Test
    void testLargeFile() {

        FileHeader largeHeader = new FileHeader(
                5000000000L, "bin", 1, root);

        CompressionResult r = new CompressionResult(
                largeHeader, frequencies, codes,
                outputFile, 2500000000L, 0);

        assertEquals(2500000000L, r.getSavedBytes());
        assertEquals(2.0, r.getCompressionRatio(), 0.0001);
        assertEquals(50.0, r.getSpaceSaving(), 0.0001);
    }

    @Test
    void testArrayProtection() {

        //modify original arrays
        frequencies['A'] = 500;
        codes['A'] = "111";

        assertEquals(1000, result.getFrequencies()['A']);
        assertEquals("0", result.getCodes()['A']);

        //modify returned arrays
        long[] copy = result.getFrequencies();
        String[] codeCopy = result.getCodes();

        copy['A'] = 200;
        codeCopy['A'] = "101";

        assertEquals(1000, result.getFrequencies()['A']);
        assertEquals("0", result.getCodes()['A']);
    }

    @Test
    void testStoredObjects() {

        assertSame(header, result.getHeader());
        assertSame(root, result.getRoot());
        assertSame(outputFile, result.getOutputFile());

        assertEquals(1, result.getUniqueBytes());
    }
}