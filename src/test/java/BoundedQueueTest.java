import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class BoundedQueueTest {

    // Проверка создания очереди с допустимой вместимостью
    @Test
    void shouldCreateQueueWithPositiveCapacity() {
        BoundedQueue<Integer> queue = new BoundedQueue<>(5);

        assertEquals(0, queue.size());
        assertTrue(queue.isEmpty());
        assertFalse(queue.isFull());
    }

    // Проверка запрета нулевой и отрицательной вместимости
    @Test
    void shouldRejectInvalidCapacity() {
        assertThrows(IllegalArgumentException.class,
                () -> new BoundedQueue<>(0));

        assertThrows(IllegalArgumentException.class,
                () -> new BoundedQueue<>(-1));
    }

    // Проверка порядка FIFO
    @Test
    void shouldFollowFifoOrder() {
        BoundedQueue<Integer> queue = new BoundedQueue<>(3);

        queue.enqueue(10);
        queue.enqueue(20);
        queue.enqueue(30);

        assertEquals(10, queue.dequeue());
        assertEquals(20, queue.dequeue());
        assertEquals(30, queue.dequeue());
    }

    // Проверка заполнения очереди
    @Test
    void shouldDetectFullQueue() {
        BoundedQueue<Integer> queue = new BoundedQueue<>(2);

        queue.enqueue(1);
        queue.enqueue(2);

        assertTrue(queue.isFull());
        assertEquals(2, queue.size());

        assertThrows(IllegalStateException.class,
                () -> queue.enqueue(3));
    }

    // Проверка извлечения из пустой очереди
    @Test
    void shouldRejectDequeueFromEmptyQueue() {
        BoundedQueue<Integer> queue = new BoundedQueue<>(3);

        assertThrows(NoSuchElementException.class,
                queue::dequeue);
    }

    // Проверка peek: элемент возвращается, но не удаляется
    @Test
    void shouldReturnFirstElementWithoutRemovingIt() {
        BoundedQueue<Integer> queue = new BoundedQueue<>(3);

        queue.enqueue(10);
        queue.enqueue(20);

        assertEquals(10, queue.peek());
        assertEquals(2, queue.size());
        assertEquals(10, queue.peek());
    }

    // Проверка запрета добавления null
    @Test
    void shouldRejectNullElements() {
        BoundedQueue<Integer> queue = new BoundedQueue<>(3);

        assertThrows(NullPointerException.class,
                () -> queue.enqueue(null));
    }

    // Проверка циклического перемещения индексов
    @Test
    void shouldReuseFreedPositions() {
        BoundedQueue<Integer> queue = new BoundedQueue<>(3);

        queue.enqueue(1);
        queue.enqueue(2);
        queue.enqueue(3);

        assertEquals(1, queue.dequeue());

        queue.enqueue(4);

        assertEquals(2, queue.dequeue());
        assertEquals(3, queue.dequeue());
        assertEquals(4, queue.dequeue());

        assertTrue(queue.isEmpty());
    }

    // Проверка очереди вместимостью в один элемент
    @Test
    void shouldWorkWithCapacityOne() {
        BoundedQueue<Integer> queue = new BoundedQueue<>(1);

        queue.enqueue(100);

        assertTrue(queue.isFull());
        assertEquals(100, queue.dequeue());
        assertTrue(queue.isEmpty());
    }
}