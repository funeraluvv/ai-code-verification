
import java.util.NoSuchElementException;

/**
 * Класс для проведения динамических экспериментов
 * с ограниченной очередью BoundedQueue.
 */
public class QueueExperiment {

    public static void main(String[] args) {

        normalScenario();

        boundaryScenario();

        fifoScenario();

        additionalBoundaryScenario();

        stressScenario();
    }

    /**
     * Сценарий 1. Проверка обычной работы очереди.
     */
    private static void normalScenario() {
        System.out.println("\nСценарий 1. Обычная работа");

        BoundedQueue<String> queue = new BoundedQueue<>(2);

        queue.enqueue("a");
        queue.enqueue("b");

        System.out.println("Первый элемент: " + queue.peek());

        System.out.println("Извлечено: " + queue.dequeue());
        System.out.println("Извлечено: " + queue.dequeue());

        System.out.println("Размер очереди: " + queue.size());
        System.out.println("Очередь пуста: " + queue.isEmpty());
    }

    /**
     * Сценарий 2. Проверка граничных ситуаций.
     */
    private static void boundaryScenario() {
        System.out.println("\nСценарий 2. Граничные ситуации");

        BoundedQueue<String> queue = new BoundedQueue<>(2);

        // Попытка извлечения из пустой очереди.
        try {
            queue.dequeue();
            System.out.println("ОШИБКА: исключение не возникло");
        } catch (NoSuchElementException e) {
            System.out.println(
                    "Ожидаемое исключение при извлечении: "
                            + e.getClass().getSimpleName()
            );
        }

        // Заполняем очередь.
        queue.enqueue("a");
        queue.enqueue("b");

        // Попытка добавить элемент в заполненную очередь.
        try {
            queue.enqueue("c");
            System.out.println("ОШИБКА: исключение не возникло");
        } catch (IllegalStateException e) {
            System.out.println(
                    "Ожидаемое исключение при добавлении: "
                            + e.getClass().getSimpleName()
            );
        }

        System.out.println("Размер очереди: " + queue.size());
        System.out.println("Очередь заполнена: " + queue.isFull());
    }

    /**
     * Сценарий 3. Проверка порядка FIFO
     * и повторного использования ячеек массива.
     */
    private static void fifoScenario() {
        System.out.println("\nСценарий 3. Проверка FIFO");

        BoundedQueue<String> queue = new BoundedQueue<>(2);

        queue.enqueue("a");
        queue.enqueue("b");

        String first = queue.dequeue();

        // Добавляем новый элемент после освобождения ячейки.
        queue.enqueue("c");

        String second = queue.dequeue();
        String third = queue.dequeue();

        System.out.println(
                "Порядок извлечения: "
                        + first + ", " + second + ", " + third
        );

        boolean correct = first.equals("a")
                && second.equals("b")
                && third.equals("c");

        System.out.println("Свойство FIFO соблюдается: " + correct);
    }

    /**
     * Сценарий 4. Дополнительные граничные проверки.
     */
    private static void additionalBoundaryScenario() {
        System.out.println("\nСценарий 4. Дополнительные граничные проверки");

        // Проверка создания очереди с нулевой вместимостью.
        try {
            new BoundedQueue<String>(0);
            System.out.println("ОШИБКА: очередь создана");
        } catch (IllegalArgumentException e) {
            System.out.println(
                    "Ожидаемое исключение при capacity = 0: "
                            + e.getClass().getSimpleName()
            );
        }

        // Проверка добавления null.
        BoundedQueue<String> queue = new BoundedQueue<>(2);

        try {
            queue.enqueue(null);
            System.out.println("ОШИБКА: null добавлен");
        } catch (NullPointerException e) {
            System.out.println(
                    "Ожидаемое исключение при добавлении null: "
                            + e.getClass().getSimpleName()
            );
        }

        System.out.println("Размер очереди: " + queue.size());
    }

    /**
     * Сценарий 5. Проверка большого количества операций.
     */
    private static void stressScenario() {
        System.out.println("\nСценарий 5. Проверка большого количества операций");

        BoundedQueue<Integer> queue = new BoundedQueue<>(10);

        int operations = 1000;
        int inserted = 0;
        int removed = 0;

        for (int i = 0; i < operations; i++) {

            // Добавляем элемент.
            queue.enqueue(i);
            inserted++;

            // Извлекаем элемент.
            int value = queue.dequeue();

            if (value != i) {
                throw new IllegalStateException(
                        "Нарушен FIFO: ожидалось " + i + ", получено " + value
                );
            }

            removed++;
        }

        System.out.println("Добавлено элементов: " + inserted);
        System.out.println("Извлечено элементов: " + removed);
        System.out.println("Итоговый размер: " + queue.size());
        System.out.println("Очередь пуста: " + queue.isEmpty());
    }
}
