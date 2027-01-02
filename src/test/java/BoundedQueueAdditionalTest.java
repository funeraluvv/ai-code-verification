
import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class BoundedQueueAdditionalTest {

    // Проверка извлечения единственного элемента из очереди.
    @Test
    void shouldDequeueLastElement() {
        BoundedQueue<Integer> queue = new BoundedQueue<>(3);

        queue.enqueue(10);

        assertEquals(10, queue.dequeue());

        assertTrue(queue.isEmpty());
        assertEquals(0, queue.size());
    }

    // Проверка повторного использования очереди после полного опустошения.
    @Test
    void shouldAllowEnqueueAfterQueueBecomesEmpty() {
        BoundedQueue<Integer> queue = new BoundedQueue<>(2);

        queue.enqueue(10);
        queue.enqueue(20);

        queue.dequeue();
        queue.dequeue();

        queue.enqueue(30);

        assertEquals(1, queue.size());
        assertEquals(30, queue.dequeue());
        assertTrue(queue.isEmpty());
    }

    // Проверка, что неудачное добавление не изменяет содержимое очереди.
    @Test
    void shouldNotChangeQueueAfterEnqueueToFullQueue() {
        BoundedQueue<Integer> queue = new BoundedQueue<>(2);

        queue.enqueue(10);
        queue.enqueue(20);

        assertThrows(IllegalStateException.class,
                () -> queue.enqueue(30));

        assertEquals(2, queue.size());
        assertEquals(10, queue.dequeue());
        assertEquals(20, queue.dequeue());
    }

    // Проверка, что peek() не изменяет очередь.
    @Test
    void shouldNotChangeQueueAfterPeek() {
        BoundedQueue<Integer> queue = new BoundedQueue<>(3);

        queue.enqueue(10);
        queue.enqueue(20);
        queue.enqueue(30);

        int initialSize = queue.size();

        assertEquals(10, queue.peek());
        assertEquals(initialSize, queue.size());

        assertEquals(10, queue.dequeue());
        assertEquals(20, queue.dequeue());
        assertEquals(30, queue.dequeue());
    }

    // Проверка запрета просмотра пустой очереди.
    @Test
    void shouldRejectPeekFromEmptyQueue() {
        BoundedQueue<Integer> queue = new BoundedQueue<>(3);

        assertThrows(NoSuchElementException.class,
                queue::peek);

        assertTrue(queue.isEmpty());
    }

    // Проверка корректной работы при многократном циклическом переходе.
    @Test
    void shouldPreserveFifoAfterMultipleWrapArounds() {
        BoundedQueue<Integer> queue = new BoundedQueue<>(3);

        for (int i = 1; i <= 9; i++) {
            queue.enqueue(i);

            assertEquals(i, queue.dequeue());
        }

        assertTrue(queue.isEmpty());
        assertEquals(0, queue.size());
    }

    // Проверка того, что null не добавляется даже в пустую очередь.
    @Test
    void shouldRemainEmptyAfterNullEnqueue() {
        BoundedQueue<Integer> queue = new BoundedQueue<>(3);

        assertThrows(NullPointerException.class,
                () -> queue.enqueue(null));

        assertTrue(queue.isEmpty());
        assertEquals(0, queue.size());
    }

    // Проверка невозможности извлечения после удаления всех элементов.
    @Test
    void shouldRejectDequeueAfterRemovingAllElements() {
        BoundedQueue<Integer> queue = new BoundedQueue<>(2);

        queue.enqueue(10);
        queue.enqueue(20);

        queue.dequeue();
        queue.dequeue();

        assertThrows(NoSuchElementException.class,
                queue::dequeue);

        assertTrue(queue.isEmpty());
    }
}
