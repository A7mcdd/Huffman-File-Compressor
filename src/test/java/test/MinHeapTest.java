package test;

import datastructures.MinHeap;
import model.HuffmanNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class MinHeapTest {

    private MinHeap heap;

    @BeforeEach
    void setUp() {
        heap = new MinHeap();
    }

    @Test
    void testEmptyHeap() {
        assertTrue(heap.isEmpty());
        assertEquals(0, heap.getSize());
        assertNull(heap.findMin());
        assertNull(heap.deleteMin());
    }

    @Test
    void testInsert() {
        HuffmanNode node = new HuffmanNode(65, 10);

        heap.insert(node);

        assertFalse(heap.isEmpty());
        assertEquals(1, heap.getSize());
        assertSame(node, heap.findMin());
    }

    @Test
    void testFindMin() {
        heap.insert(new HuffmanNode(65, 45));
        heap.insert(new HuffmanNode(66, 13));
        heap.insert(new HuffmanNode(67, 12));
        heap.insert(new HuffmanNode(68, 16));
        heap.insert(new HuffmanNode(69, 9));
        heap.insert(new HuffmanNode(70, 5));

        assertEquals(5, heap.findMin().getFrequency());
        assertEquals(6, heap.getSize());
    }

    @Test
    void testDeleteMin() {
        heap.insert(new HuffmanNode(65, 30));
        heap.insert(new HuffmanNode(66, 10));
        heap.insert(new HuffmanNode(67, 20));

        assertEquals(10, heap.deleteMin().getFrequency());
        assertEquals(20, heap.findMin().getFrequency());
        assertEquals(2, heap.getSize());
    }

    @Test
    void testDeleteAll() {
        int[] frequencies = {45, 13, 12, 16, 9, 5};
        int[] expected = {5, 9, 12, 13, 16, 45};

        for (int i = 0; i < frequencies.length; i++) {
            heap.insert(new HuffmanNode(i, frequencies[i]));
        }

        for (int i = 0; i < expected.length; i++) {
            assertEquals(expected[i], heap.deleteMin().getFrequency());
        }

        assertTrue(heap.isEmpty());
        assertEquals(0, heap.getSize());
    }

    @Test
    void testSingleNode() {
        HuffmanNode node = new HuffmanNode(65, 100);

        heap.insert(node);

        assertSame(node, heap.deleteMin());
        assertTrue(heap.isEmpty());
        assertNull(heap.findMin());
    }

    @Test
    void testEqualFrequencies() {
        heap.insert(new HuffmanNode(65, 10));
        heap.insert(new HuffmanNode(66, 10));
        heap.insert(new HuffmanNode(67, 10));

        assertEquals(10, heap.deleteMin().getFrequency());
        assertEquals(10, heap.deleteMin().getFrequency());
        assertEquals(10, heap.deleteMin().getFrequency());

        assertTrue(heap.isEmpty());
    }

    @Test
    void testDescendingOrder() {
        for (int i = 100; i >= 1; i--) {
            heap.insert(new HuffmanNode(i, i));
        }

        for (int i = 1; i <= 100; i++) {
            assertEquals(i, heap.deleteMin().getFrequency());
        }
    }

    @Test
    void testFullHeap() {
        for (int i = 0; i < 256; i++) {
            heap.insert(new HuffmanNode(i, i + 1));
        }

        assertEquals(256, heap.getSize());
        assertEquals(1, heap.findMin().getFrequency());

        assertThrows(IllegalStateException.class,
                () -> heap.insert(new HuffmanNode(65, 10)));
    }

    @Test
    void testNullNode() {
        assertThrows(IllegalArgumentException.class,
                () -> heap.insert(null));
    }

    @Test
    void testLargeFrequency() {
        heap.insert(new HuffmanNode(65, 5000000000L));
        heap.insert(new HuffmanNode(66, 3000000000L));
        heap.insert(new HuffmanNode(67, 4000000000L));

        assertEquals(3000000000L, heap.deleteMin().getFrequency());
        assertEquals(4000000000L, heap.deleteMin().getFrequency());
        assertEquals(5000000000L, heap.deleteMin().getFrequency());
    }

    @Test
    void testMergeNodes() {
        heap.insert(new HuffmanNode(70, 5));
        heap.insert(new HuffmanNode(69, 9));
        heap.insert(new HuffmanNode(67, 12));

        HuffmanNode x = heap.deleteMin();
        HuffmanNode y = heap.deleteMin();

        HuffmanNode z = new HuffmanNode(x, y);

        heap.insert(z);

        assertEquals(2, heap.getSize());
        assertEquals(12, heap.deleteMin().getFrequency());
        assertEquals(14, heap.deleteMin().getFrequency());
    }
}