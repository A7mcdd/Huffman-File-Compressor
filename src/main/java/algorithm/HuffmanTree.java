package algorithm;

import datastructures.MinHeap;
import model.HuffmanNode;

public class HuffmanTree {
    private HuffmanNode root;
    private String[] codes;

    public HuffmanTree() {
        root = null;
        codes = new String[256];
    }

    //time: O(256 + n log n), space: O(n)
    private MinHeap createHeap(long[] frequencies) {
        MinHeap heap = new MinHeap();

        for (int i = 0; i < frequencies.length; i++) {
            if (frequencies[i] < 0)
                throw new IllegalArgumentException("negative frequency");
            if (frequencies[i] == 0){continue;} //skip unused bytes

            HuffmanNode node = new HuffmanNode(i, frequencies[i]);
            heap.insert(node);
        }
        return heap;
    }

    //time: O(256 + k log k), space: O(k)
    public void buildTree(long[] frequencies) {
        if (frequencies == null || frequencies.length != 256)
            throw new IllegalArgumentException("invalid frequency table");

        codes = new String[256];//reset previous codes


        MinHeap heap = createHeap(frequencies);
        // merge until one node remains
        while (heap.getSize() > 1) {
            // get the two smallest nodes
            HuffmanNode x = heap.deleteMin();
            HuffmanNode y = heap.deleteMin();
            HuffmanNode z = new HuffmanNode(x, y);// merge x and y

            heap.insert(z);
        }

        //last node is root
        root = heap.deleteMin();
    }

    //time: O(k + L), space: O(h)
    private void generateCodes(HuffmanNode node, char[] path, int depth) {
        if (node.isLeaf()) {
            codes[node.getValue()] = new String(path, 0, depth);//save the code when reaching a leaf
            return;
        }

        //left -> 0
        path[depth] = '0';
        generateCodes(node.getLeft(), path, depth + 1);

        //right -> 1
        path[depth] = '1';
        generateCodes(node.getRight(), path, depth + 1);
    }

    public void generateCodes() {
        if (root == null) return; //empty file

        // single unique byte
        if (root.isLeaf()) {
            codes[root.getValue()] = "0";
            return;
        }
        char[] path = new char[256];
        generateCodes(root, path, 0);
    }

    public HuffmanNode getRoot() {
        return root;
    }
    public String[] getCodes() {
        return codes.clone();
    }
    public String getCode(int value) {
        return codes[value];
    }
}
