Лабораторна робота №5
Тема: Двосторонній бінарний та синтаксичний інтероп між мовами Java 25 LTS та Kotlin 2.3.0.

Мета: Навчитися проєктувати бінарно сумісний ABI між Java 25 та Kotlin, моделювати дані за допомогою Java record типів, керувати null-safety на кордоні мов через стандарт JSpecify (@NullMarked, @Nullable), реалізовувати паралельні корутини поверх віртуальних потоків Java (Executors.newVirtualThreadPerTaskExecutor().asCoroutineDispatcher()), застосовувати анотації сумісності (@JvmOverloads, @Throws) та налаштовувати мультимовні збірки в Gradle.

Технологічний стек:
- Мова програмування: Java 25 LTS (байткод major version: 69)
- Мова сервісного шару: Kotlin 2.3.0 (kotlinx-coroutines-core, kotlinx-coroutines-jdk8)
- Система збірки: Gradle (із Version Catalog у gradle/libs.versions.toml та Gradle Wrapper)
- Контроль Null-Safety: JSpecify (@NullMarked, @Nullable, -Xjsr305=strict)
- Тестування: JUnit 5

Розрахунок варіанта:
Номер варіанта визначено за порядковим номером студента у списку групи (номер 9).
Формула розрахунку: 9 mod 3 = 0.
Варіант 0: Мультивалютний банківський агрегатор та оцінка ризиків.

Опис реалізації проєкту:
- Моделі даних ConversionRequest та RateFeePolicy реалізовані як незмінні Java record у пакеті ua.kpi.comsys.polyglot.java; ConversionRequest у компактному конструкторі перевіряє валюти на null (NullPointerException) та суму на додатність (IllegalArgumentException).
- Для пакету ua.kpi.comsys.polyglot.java налаштовано анотацію @NullMarked у package-info.java, а метод findExchangeRate у класі JavaRateRepository повертає @Nullable BigDecimal з імітацією затримки 150–250 мс та містить константу MODULE_CODE = "FX-RISK-25" і метод getFeePolicy.
- У пакеті ua.kpi.comsys.polyglot.kotlin реалізовано extension-функцію JavaRateRepository.formattedHeader() для формування заголовка провайдера та сервіс CurrencyRiskProcessor.
- Клас CurrencyRiskProcessor виконує паралельну обробку запитів у coroutineScope через async поверх диспетчера віртуальних потоків (Executors.newVirtualThreadPerTaskExecutor().asCoroutineDispatcher()), обробляє відсутні курси через fallbackRate та оператор Елвіса (?:) і надає фасад convertBatchAsync (CompletableFuture<List<BigDecimal>>) із @JvmOverloads та @Throws(IllegalArgumentException::class).
- Клієнтський клас HybridApp демонструє виклик Java-репозиторію, Kotlin extension-функції (RepositoryExtensionsKt.formattedHeader) та асинхронної обробки конвертацій через CompletableFuture.
- Конфігурація збірки у build.gradle.kts та gradle/libs.versions.toml налаштована на JDK 25 toolchain, JvmTarget.JVM_25, залежності JSpecify, корутин та JUnit 5, а також залежність compileJava від compileKotlin.

Верифікація байткоду та інтеропу:
- Перевірка згенерованих class-файлів Kotlin через javap -v підтверджує цільовий байткод Java 25 (major version: 69).
- Повна збірка через .\gradlew.bat build проходить успішно (BUILD SUCCESSFUL), а клієнтський код і тести взаємодіють із класами та функціями Kotlin.

Скріншот успішної збірки:
![Результат виконання .\gradlew.bat build](image.png)

Покриття тестами:
- Проєкт покритий юніт-тестами у класі PolyglotInteropTest (пакет ua.kpi.comsys.polyglot).
- Перевірено валідацію параметрів ConversionRequest (null-валюти, нульова та від'ємна сума), роботу extension-функції formattedHeader та політики комісій VIP, а також пакетну конвертацію через convertBatchAsync із відомими курсами та fallbackRate.

Як запустити юніт-тести та перевірити проєкт:
1. Відкрийте папку lab5 у середовищі розробки Visual Studio Code або перейдіть до неї у терміналі.
2. Запустіть юніт-тести через зелені кнопки запуску у файлі PolyglotInteropTest.java або виконайте у терміналі:
   - Windows: .\gradlew.bat test
3. Для повної збірки проєкту виконайте .\gradlew.bat build.
4. Для перевірки байткоду Java 25 виконайте:
   - PowerShell: & "D:\java\jdk-25.0.5.1\bin\javap.exe" -v build\classes\kotlin\main\ua\kpi\comsys\polyglot\kotlin\*.class | Select-String "major version"
5. Переконайтеся в успішному результаті за зеленими галочками тестів, повідомленням BUILD SUCCESSFUL та виводом major version: 69.