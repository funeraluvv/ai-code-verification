import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BoundedQueueModelTraceTest {

    // TS-01. Нормальная трасса:
    // Init -> Enqueue(a) -> Enqueue(b) -> Peek
    // -> Dequeue -> Dequeue

    @Test
    void shouldFollowNormalModelTrace() {
        BoundedQueue<String> queue = new BoundedQueue<>(2);

        // Enqueue(a)
        queue.enqueue("a");
        assertEquals(1, queue.size());

        // Enqueue(b)
        queue.enqueue("b");
        assertEquals(2, queue.size());
        assertTrue(queue.isFull());

        // Peek
        assertEquals("a", queue.peek());
        assertEquals(2, queue.size());

        // Dequeue
        assertEquals("a", queue.dequeue());
        assertEquals(1, queue.size());

        // Dequeue
        assertEquals("b", queue.dequeue());
        assertEquals(0, queue.size());
        assertTrue(queue.isEmpty());
    }

    // TS-02. Граничная трасса:
    // Init -> Enqueue(a) -> Enqueue(b) -> Dequeue
    // -> Enqueue(c) -> Dequeue -> Dequeue

    @Test
    void shouldFollowBoundaryModelTrace() {
        BoundedQueue<String> queue = new BoundedQueue<>(2);

        // Enqueue(a)
        queue.enqueue("a");
        assertEquals(1, queue.size());

        // Enqueue(b)
        queue.enqueue("b");
        assertEquals(2, queue.size());
        assertTrue(queue.isFull());

        // Dequeue
        assertEquals("a", queue.dequeue());
        assertEquals(1, queue.size());

        // Enqueue(c)
        queue.enqueue("c");
        assertEquals(2, queue.size());
        assertTrue(queue.isFull());

        // Dequeue
        assertEquals("b", queue.dequeue());
        assertEquals(1, queue.size());

        // Dequeue
        assertEquals("c", queue.dequeue());
        assertEquals(0, queue.size());
        assertTrue(queue.isEmpty());
    }

    // TS-03. Проверка оракула FIFO:
    // Init -> Enqueue(a) -> Enqueue(b) -> Dequeue

    @Test
    void shouldDetectViolationOfFifoOrder() {
        BoundedQueue<String> queue = new BoundedQueue<>(2);

        queue.enqueue("a");
        queue.enqueue("b");

        // Первым должен извлекаться элемент "a".
        assertEquals("a", queue.dequeue());

        // После этого в очереди должен остаться элемент "b".
        assertEquals("b", queue.dequeue());

        assertTrue(queue.isEmpty());
    }
}