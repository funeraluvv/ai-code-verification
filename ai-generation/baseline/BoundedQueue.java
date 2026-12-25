
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * Ограниченная очередь, работающая по принципу FIFO.
 *
 * @param <T> тип хранимых элементов
 */
public final class BoundedQueue<T> {

    private final Object[] elements;
    private final int capacity;

    private int head;
    private int tail;
    private int size;

    /**
     * Создаёт очередь заданной вместимости.
     *
     * @param capacity максимальное количество элементов
     */
    public BoundedQueue(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException(
                    "Capacity must be positive"
            );
        }

        this.capacity = capacity;
        this.elements = new Object[capacity];
        this.head = 0;
        this.tail = 0;
        this.size = 0;
    }

    /**
     * Добавляет элемент в конец очереди.
     *
     * @param element добавляемый элемент
     */
    public void enqueue(T element) {
        Objects.requireNonNull(element, "Element cannot be null");

        if (isFull()) {
            throw new IllegalStateException("Queue is full");
        }

        elements[tail] = element;
        tail = (tail + 1) % capacity;
        size++;
    }

    /**
     * Извлекает первый элемент очереди.
     *
     * @return извлечённый элемент
     */
    @SuppressWarnings("unchecked")
    public T dequeue() {
        if (isEmpty()) {
            throw new NoSuchElementException("Queue is empty");
        }

        T element = (T) elements[head];
        elements[head] = null;
        head = (head + 1) % capacity;
        size--;

        return element;
    }

    /**
     * Возвращает первый элемент без его удаления.
     *
     * @return первый элемент очереди
     */
    @SuppressWarnings("unchecked")
    public T peek() {
        if (isEmpty()) {
            throw new NoSuchElementException("Queue is empty");
        }

        return (T) elements[head];
    }

    /**
     * Возвращает количество элементов.
     *
     * @return текущий размер очереди
     */
    public int size() {
        return size;
    }

    /**
     * Проверяет, пуста ли очередь.
     *
     * @return true, если очередь пуста
     */
    public boolean isEmpty() {
        return size == 0;
    }

    /**
     * Проверяет, заполнена ли очередь.
     *
     * @return true, если очередь заполнена
     */
    public boolean isFull() {
        return size == capacity;
    }
}
