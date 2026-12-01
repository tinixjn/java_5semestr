Лабораторна робота №4
Тема: Високопродуктивні сервіси на віртуальних потоках (Virtual Threads & Performance Benchmarking).

Мета: Навчитися проєктувати високонавантажені I/O-bound сервіси нової генерації на стабільних механізмах Java 25 LTS, вимірювати та аналізувати метрики продуктивності при масштабуванні до десятків тисяч одночасних запитів.

Технологічний стек:
- Мова програмування: Java 25 LTS
- Система збірки: Gradle (із Version Catalog у gradle/libs.versions.toml)
- Тестування: JUnit 5

Розрахунок варіанта:
Номер варіанта визначено за порядковим номером студента у списку групи (номер 9).
Формула розрахунку: 9 mod 3 = 0.
Варіант 0: Агрегатор тарифів авіаперельотів та готелів (FlightHotelAggregator).

Опис реалізації проєкту:
- Усі моделі даних (SearchQuery, TravelOffer, AggregatedResult), інтерфейс та сервіси реалізовано у пакеті ua.kpi.comsys.vthreads.
- Модель SearchQuery виконує сувору валідацію полів (IATA-коди у верхньому регістрі, різні origin та destination, дата у майбутньому до 1 року) з викиданням IllegalArgumentException.
- Реалізовано три незалежні моделі паралельного опитування провайдерів (SkyScanner, Booking, Expedia) із затримкою 200–800 мс та ігноруванням збоїв (15% ймовірність): ThreadPoolFlightHotelAggregator (фіксований пул на 10 потоків), CompletableFutureFlightHotelAggregator (асинхронні ланцюжки через CompletableFuture.allOf) та VirtualThreadFlightHotelAggregator (Executors.newVirtualThreadPerTaskExecutor).
- Додано клас PerformanceBenchmarkMain із прогрівом (1 000 запитів), заміром 10 000 запитів, підрахунком throughput, p50/p95/p99 latency, Peak Threads та Heap Usage.

Результати навантажувального бенчмаркінгу (10 000 запитів після прогріву):
- ThreadPoolExecutor (10): Throughput 6,65 ops/sec | p50: 757322 ms, p95: 1429754 ms, p99: 1489157 ms | Peak Threads: 22 | Heap: 32 MB
- CompletableFuture: Throughput 1,99 ops/sec | p50: 2512688 ms, p95: 4784427 ms, p99: 4983274 ms | Peak Threads: 22 | Heap: 59 MB
- Virtual Threads: Throughput 8467,34 ops/sec | p50: 763 ms, p95: 976 ms, p99: 1009 ms | Peak Threads: 22 | Heap: 136 MB

Покриття тестами:
- Проєкт покритий юніт-тестами у класі FlightHotelAggregatorTest.
- Перевірено валідацію полів SearchQuery, реакцію на null-запити та роботу всіх трьох реалізацій агрегатора.

Як запустити юніт-тести та бенчмарк:
1. Відкрийте папку lab4 у середовищі розробки Visual Studio Code.
2. Перейдіть до файлу FlightHotelAggregatorTest.java у папці тестів та запустіть тести (або виконайте gradle test у терміналі).
3. Для перевірки продуктивності запустіть метод main у класі PerformanceBenchmarkMain.
4. Перевірте успішність виконання тестів за зеленими галочками або повідомленням про успішну збірку.