import java.util.ArrayList;

public class MinHeap {

    private final ArrayList<Unit> heap;

    /**
     * Creates an empty Min Heap used to determine unit turn order
     */
    public MinHeap() {
        heap = new ArrayList<>();
    }

    /**
     * Returns index of node's parent
     */
    private int parent(int index) {
        return (index - 1) / 2;
    }

    /**
     * Returns index of node's left child
     */
    private int leftChild(int index) {
        return 2 * index + 1;
    }

    /**
     * Returns index of node's right child
     */
    private int rightChild(int index) {
        return 2 * index + 2;
    }

    /**
     * Converts a unit's Speed into Min Heap priority:
     *
     * Higher Speed values should act first.
     * Speed is negated so that faster units receive lower priority values
     * (Because a Min Heap extracts the smallest value first)
     *
     * Example:
     * Speed 10 = Priority -10
     * Speed 4  = Priority -4
     *
     * Therefore, Speed 10 unit is extracted first
     */
    private int getPriority(Unit unit) {
        return -unit.getSpeed();
    }

    /**
     * Swaps two elements in the heap
     */
    private void swap(int firstIndex, int secondIndex) {
        Unit temp = heap.get(firstIndex);
        heap.set(firstIndex, heap.get(secondIndex));
        heap.set(secondIndex, temp);
    }

    /**
     * Restores the Min Heap property after inserting unit
     */
    private void heapifyUp(int index) {
        while (index > 0
                && getPriority(heap.get(index))
                < getPriority(heap.get(parent(index)))) {

            swap(index, parent(index));
            index = parent(index);
        }
    }

    /**
     * Restores the Min Heap property after removing root
     */
    private void heapifyDown(int index) {
        int smallest = index;
        int left = leftChild(index);
        int right = rightChild(index);

        if (left < heap.size()
                && getPriority(heap.get(left))
                < getPriority(heap.get(smallest))) {

            smallest = left;
        }

        if (right < heap.size()
                && getPriority(heap.get(right))
                < getPriority(heap.get(smallest))) {

            smallest = right;
        }

        if (smallest != index) {
            swap(index, smallest);
            heapifyDown(smallest);
        }
    }

    /**
     * Adds unit to the heap while maintaining heap order
     *
     * @param unit unit to add
     */
    public void add(Unit unit) {
        if (unit == null) {
            throw new IllegalArgumentException("Unit cannot be null.");
        }

        heap.add(unit);
        heapifyUp(heap.size() - 1);
    }

    /**
     * Removes + returns highest priority unit:
     *
     * Because Speed is converted to negative priority, returns
     * the surviving unit with the highest Speed value
     *
     * @return next unit in turn order
     */
    public Unit extractMin() {
        if (heap.isEmpty()) {
            throw new IllegalStateException(
                    "Cannot extract from an empty heap.");
        }

        Unit min = heap.get(0);
        Unit last = heap.remove(heap.size() - 1);

        if (!heap.isEmpty()) {
            heap.set(0, last);
            heapifyDown(0);
        }

        return min;
    }

    /**
     * Returns whether heap contains no units
     */
    public boolean isEmpty() {
        return heap.isEmpty();
    }

    /**
     * Returns number of units currently stored in heap
     */
    public int size() {
        return heap.size();
    }
}