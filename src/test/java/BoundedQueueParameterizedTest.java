import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class BoundedQueueParameterizedTest {

    // Проверка создания очереди с разными допустимыми значениями вместимости.
    @ParameterizedTest
    @ValueSource(ints = {1, 2, 3, 5, 10})
    void shouldCreateQueueWithDifferentPositiveCapacities(int capacity) {
        BoundedQueue<Integer> queue = new BoundedQueue<>(capacity);

        assertEquals(0, queue.size());
        assertTrue(queue.isEmpty());
        assertFalse(queue.isFull());
    }

    // Проверка отклонения нулевой и отрицательной вместимости.
    @ParameterizedTest
    @ValueSource(ints = {0, -1, -2, -10})
    void shouldRejectDifferentInvalidCapacities(int capacity) {
        assertThrows(
                IllegalArgumentException.class,
                () -> new BoundedQueue<Integer>(capacity)
        );
    }
}