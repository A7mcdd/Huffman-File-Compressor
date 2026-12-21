package test;

import algorithm.HuffmanTree;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class HuffmanTreeTest {

    private HuffmanTree tree;
    private long[] frequencies;

    @BeforeEach
    void setUp() {
        tree = new HuffmanTree();
        frequencies = new long[256];
    }

    // example from the lecture
    private void loadExample() {
        frequencies['A'] = 45;
        frequencies['B'] = 13;
        frequencies['C'] = 12;
        frequencies['D'] = 16;
        frequencies['E'] = 9;
        frequencies['F'] = 5;
    }

    private void build() {
        tree.buildTree(frequencies);
        tree.generateCodes();
    }

    @Test
    void testLectureExample() {
        loadExample();
        build();

        assertEquals("0", tree.getCode('A'));
        assertEquals("101", tree.getCode('B'));
        assertEquals("100", tree.getCode('C'));
        assertEquals("111", tree.getCode('D'));
        assertEquals("1101", tree.getCode('E'));
        assertEquals("1100", tree.getCode('F'));
    }

    @Test
    void testRootFrequency() {
        loadExample();
        build();

        assertNotNull(tree.getRoot());
        assertEquals(100, tree.getRoot().getFrequency());
        assertFalse(tree.getRoot().isLeaf());
    }

    @Test
    void testEncodingCost() {
        loadExample();
        build();

        long totalBits = 0;

        for (int i = 0; i < frequencies.length; i++) {

            if (frequencies[i] > 0) {
                totalBits += frequencies[i] * tree.getCode(i).length();
            }
        }

        assertEquals(224, totalBits);
    }

    @Test
    void testEmptyFile() {
        build();

        assertNull(tree.getRoot());

        String[] codes = tree.getCodes();

        for (int i = 0; i < codes.length; i++) {
            assertNull(codes[i]);
        }
    }

    @Test
    void testSingleByte() {
        frequencies['A'] = 100;

        build();

        assertTrue(tree.getRoot().isLeaf());
        assertEquals(100, tree.getRoot().getFrequency());
        assertEquals("0", tree.getCode('A'));
        assertNull(tree.getCode('B'));
    }

    @Test
    void testTwoBytes() {
        frequencies['A'] = 10;
        frequencies['B'] = 20;

        build();

        assertEquals("0", tree.getCode('A'));
        assertEquals("1", tree.getCode('B'));
        assertEquals(30, tree.getRoot().getFrequency());
    }

    @Test
    void testEqualFrequencies() {
        frequencies['A'] = 10;
        frequencies['B'] = 10;
        frequencies['C'] = 10;
        frequencies['D'] = 10;

        build();

        assertEquals(40, tree.getRoot().getFrequency());

        for (int i = 'A'; i <= 'D'; i++) {
            assertNotNull(tree.getCode(i));
            assertEquals(2, tree.getCode(i).length());
        }
    }

    @Test
    void testPrefixFree() {
        loadExample();
        build();

        String[] codes = tree.getCodes();

        for (int i = 0; i < codes.length; i++) {

            if (codes[i] == null)
                continue;

            for (int j = 0; j < codes.length; j++) {

                if (i == j || codes[j] == null)
                    continue;

                // no code should be a prefix of another
                assertFalse(codes[j].startsWith(codes[i]));
            }
        }
    }

    @Test
    void testAllByteValues() {
        for (int i = 0; i < 256; i++) {
            frequencies[i] = 1;
        }

        build();

        assertEquals(256, tree.getRoot().getFrequency());

        for (int i = 0; i < 256; i++) {
            assertNotNull(tree.getCode(i));
            assertEquals(8, tree.getCode(i).length());
        }
    }

    @Test
    void testRebuildTree() {
        loadExample();
        build();

        frequencies = new long[256];
        frequencies['X'] = 50;

        build();

        assertNull(tree.getCode('A'));
        assertNull(tree.getCode('B'));

        assertEquals("0", tree.getCode('X'));
        assertEquals(50, tree.getRoot().getFrequency());
    }

    @Test
    void testLargeFrequencies() {
        frequencies['A'] = 3000000000L;
        frequencies['B'] = 4000000000L;

        build();

        assertEquals(7000000000L, tree.getRoot().getFrequency());
        assertEquals("0", tree.getCode('A'));
        assertEquals("1", tree.getCode('B'));
    }

    @Test
    void testNullInput() {
        assertThrows(IllegalArgumentException.class,
                () -> tree.buildTree(null));
    }

    @Test
    void testInvalidLength() {
        long[] invalid = new long[100];

        assertThrows(IllegalArgumentException.class,
                () -> tree.buildTree(invalid));
    }

    @Test
    void testNegativeFrequency() {
        frequencies['A'] = -5;

        assertThrows(IllegalArgumentException.class,
                () -> tree.buildTree(frequencies));
    }
}