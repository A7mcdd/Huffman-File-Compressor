package datastructures;

import model.HuffmanNode;

public class MinHeap {
    private HuffmanNode[] heap;
    private int size;

    public MinHeap() {
        heap = new HuffmanNode[257];
        size = 0;
    }

    private void swap(int i, int j) {
        HuffmanNode temp = heap[i];
        heap[i] = heap[j];
        heap[j] = temp;
    }

    //time: O(log n), space: O(1)
    private void percolateUp(int i) {
        while (i > 1) {
            int parent = i / 2;
            if (heap[i].getFrequency() >= heap[parent].getFrequency())
                break;
            swap(i, parent);
            i = parent;
        }
    }

    //time: O(log n), space: O(1)
    public void insert(HuffmanNode node) {
        if (node == null)
            throw new IllegalArgumentException("node is null");
        if (size == heap.length - 1)
            throw new IllegalStateException("heap is full");

        size++;
        heap[size] = node;
        percolateUp(size);
    }

    //time: O(log n), space: O(1)
    private void percolateDown(int i) {
        while (i * 2 <= size) {

            int left = i * 2;
            int right = left + 1;
            int smallest = left;

            if (right <= size &&heap[right].getFrequency() < heap[left].getFrequency()) {
                smallest = right;
            }

            if (heap[i].getFrequency() <= heap[smallest].getFrequency())
                break;

            swap(i, smallest);
            i = smallest;
        }
    }

    public HuffmanNode deleteMin() {
        if (isEmpty())
            return null;

        HuffmanNode min = heap[1];

        heap[1] = heap[size];
        heap[size] = null;
        size--;

        if (!isEmpty())
            percolateDown(1);
        return min;
    }


    public boolean isEmpty() {
        return size == 0;
    }

    public int getSize() {
        return size;
    }

    public HuffmanNode findMin() {
        if (isEmpty())
            return null;
        return heap[1];
    }


}
