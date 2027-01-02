import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BoundedQueueScenarioTest {

    @Test
    void shouldHandleProducerConsumerWorkflow() {
        // Создаём очередь вместимостью 3 элемента.
        BoundedQueue<String> queue = new BoundedQueue<>(3);

        // Этап 1. Производитель добавляет три задания.
        queue.enqueue("Задание 1");
        queue.enqueue("Задание 2");
        queue.enqueue("Задание 3");

        assertTrue(queue.isFull());
        assertEquals(3, queue.size());

        // Этап 2. Потребитель проверяет и извлекает первое задание.
        assertEquals("Задание 1", queue.peek());
        assertEquals("Задание 1", queue.dequeue());

        // После извлечения одного элемента освободилось место.
        assertEquals(2, queue.size());
        assertFalse(queue.isFull());

        // Этап 3. Производитель добавляет новое задание.
        queue.enqueue("Задание 4");

        assertTrue(queue.isFull());

        // Этап 4. Попытка добавить элемент в заполненную очередь.
        assertThrows(IllegalStateException.class,
                () -> queue.enqueue("Задание 5"));

        // Неудачная операция не должна изменить очередь.
        assertEquals(3, queue.size());

        // Этап 5. Потребитель обрабатывает оставшиеся задания.
        assertEquals("Задание 2", queue.dequeue());
        assertEquals("Задание 3", queue.dequeue());
        assertEquals("Задание 4", queue.dequeue());

        // Этап 6. Проверяем итоговое состояние.
        assertTrue(queue.isEmpty());
        assertEquals(0, queue.size());

        // Попытка извлечения из пустой очереди должна завершиться исключением.
        assertThrows(java.util.NoSuchElementException.class,
                queue::dequeue);
    }
}