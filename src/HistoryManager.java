public class HistoryManager {

    public static final int MAX_HISTORY = 10;

    private int[] stack = new int[MAX_HISTORY];
    private int top = -1;

    public void push(int bookId) {
        remove(bookId);   // hindari duplikat

        if (top == MAX_HISTORY - 1) {   // penuh: buang yang terlama
            for (int i = 1; i <= top; i++) {
                stack[i - 1] = stack[i];
            }
            top--;
        }
        stack[++top] = bookId;
    }

    public int pop() {
        if (isEmpty()) return -1;
        return stack[top--];
    }

    public int peek() {
        if (isEmpty()) return -1;
        return stack[top];
    }

    public void remove(int bookId) {
        int idx = -1;
        for (int i = 0; i <= top; i++) {
            if (stack[i] == bookId) { idx = i; break; }
        }
        if (idx == -1) return;
        for (int i = idx; i < top; i++) {
            stack[i] = stack[i + 1];
        }
        top--;
    }

    public int[] toArrayNewestFirst() {
        int[] result = new int[top + 1];
        for (int i = 0; i <= top; i++) result[i] = stack[top - i];
        return result;
    }

    public int[] toArrayOldestFirst() {
        int[] result = new int[top + 1];
        for (int i = 0; i <= top; i++) result[i] = stack[i];
        return result;
    }

    public boolean isEmpty() { return top == -1; }
    public int size()        { return top + 1; }
    public void clear()      { top = -1; }
}