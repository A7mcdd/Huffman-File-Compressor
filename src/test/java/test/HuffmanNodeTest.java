package test;

import model.HuffmanNode;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class HuffmanNodeTest {

    @Test
    void testLeafNode() {
        HuffmanNode node = new HuffmanNode(65, 45);

        assertEquals(65, node.getValue());
        assertEquals(45, node.getFrequency());

        assertNull(node.getLeft());
        assertNull(node.getRight());

        assertTrue(node.isLeaf());
    }

    @Test
    void testInternalNode() {
        HuffmanNode left = new HuffmanNode(70, 5);
        HuffmanNode right = new HuffmanNode(69, 9);

        HuffmanNode parent = new HuffmanNode(left, right);

        assertEquals(-1, parent.getValue());
        assertEquals(14, parent.getFrequency());

        assertSame(left, parent.getLeft());
        assertSame(right, parent.getRight());

        assertFalse(parent.isLeaf());
    }

    @Test
    void testMergeInternalNodes() {
        HuffmanNode a = new HuffmanNode(65, 5);
        HuffmanNode b = new HuffmanNode(66, 10);
        HuffmanNode c = new HuffmanNode(67, 15);
        HuffmanNode d = new HuffmanNode(68, 20);

        HuffmanNode left = new HuffmanNode(a, b);
        HuffmanNode right = new HuffmanNode(c, d);

        HuffmanNode root = new HuffmanNode(left, right);

        assertEquals(50, root.getFrequency());
        assertSame(left, root.getLeft());
        assertSame(right, root.getRight());

        assertFalse(root.isLeaf());
    }

    @Test
    void testMinimumByteValue() {
        HuffmanNode node = new HuffmanNode(0, 1);

        assertEquals(0, node.getValue());
        assertTrue(node.isLeaf());
    }

    @Test
    void testMaximumByteValue() {
        HuffmanNode node = new HuffmanNode(255, 1);

        assertEquals(255, node.getValue());
        assertTrue(node.isLeaf());
    }

    @Test
    void testLargeFrequency() {
        HuffmanNode left = new HuffmanNode(65, 3000000000L);
        HuffmanNode right = new HuffmanNode(66, 2000000000L);

        HuffmanNode parent = new HuffmanNode(left, right);

        assertEquals(5000000000L, parent.getFrequency());
    }

    @Test
    void testEqualFrequencies() {
        HuffmanNode left = new HuffmanNode(65, 10);
        HuffmanNode right = new HuffmanNode(66, 10);

        HuffmanNode parent = new HuffmanNode(left, right);

        assertEquals(20, parent.getFrequency());

        assertSame(left, parent.getLeft());
        assertSame(right, parent.getRight());
    }
}