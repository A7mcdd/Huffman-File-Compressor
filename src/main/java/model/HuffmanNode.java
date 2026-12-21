package model;

public class HuffmanNode {
    private final int value;
    private final long frequency;
    private final HuffmanNode left, right;

    public HuffmanNode(int value, long frequency) {
        this.value = value;
        this.frequency = frequency;
        this.left = null;
        this.right = null;
    }

    public HuffmanNode(HuffmanNode left, HuffmanNode right) {
        this.value = -1;
        this.left = left;
        this.right = right;
        this.frequency = left.frequency + right.frequency;
    }

    public boolean isLeaf() {
        return left == null && right == null;
    }
    public int getValue() {
        return value;
    }
    public long getFrequency() {
        return frequency;
    }
    public HuffmanNode getLeft() {
        return left;
    }
    public HuffmanNode getRight() {
        return right;
    }
}
