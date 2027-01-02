import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.Size;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BoundedQueuePropertiesTest {

    // Проверка общего свойства FIFO на автоматически создаваемых последовательностях.
    @Property(tries = 100)
    void queueShouldPreserveFifoOrder(
            @ForAll @Size(max = 50) List<Integer> values
    ) {
        int capacity = Math.max(1, values.size());

        BoundedQueue<Integer> queue = new BoundedQueue<>(capacity);

        // Добавляем все сгенерированные элементы.
        for (Integer value : values) {
            queue.enqueue(value);
        }

        // Извлекаем элементы и сравниваем с исходной последовательностью.
        for (Integer expected : values) {
            assertEquals(expected, queue.dequeue());
        }

        assertTrue(queue.isEmpty());
        assertEquals(0, queue.size());
    }
}