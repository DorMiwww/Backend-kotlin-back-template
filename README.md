./gradlew openApiGenerate



. Копіювання файлів
Скопіюйте вміст поточного проєкту в нову директорію, виключаючи файли збірки та локальні налаштування IDE:

bash


rsync -av --exclude="build/" --exclude=".gradle/" --exclude=".idea/" --exclude="out/" /path/from/your-template /path/to/your-new-project/
2. Перейменування проєкту та пакета
   Відкрийте новий проєкт і в файлі
   settings.gradle.kts
   змініть назву проєкту:
   kotlin


rootProject.name = "your-new-project-name"
У
build.gradle.kts
змініть назву групи (якщо потрібно):
kotlin


group = "com.yourcompany"
та оновіть налаштування генерації OpenAPI, вказавши новий пакет:
kotlin


openApiGenerate {
apiPackage.set("com.yourcompany.newproject.api")
modelPackage.set("com.yourcompany.newproject.model")
}
Перейменуйте саму структуру папок у src/main/kotlin/ та src/test/kotlin/ з example/company на вашу нову структуру пакетів (наприклад, com/yourcompany/newproject).
Оновіть оголошення package та імпорти в коді ваших класів під новий пакет.
3. Створення власних API та бази даних
   Змініть контракт в
   openapi.yaml
   , описавши потрібні вам ендпоінти.
   Згенеруйте новий код за допомогою Gradle:
   bash


./gradlew openApiGenerate
Видаліть або замініть міграцію
V1__create_tasks_table.sql
новими SQL-скриптами для створення ваших таблиць.
Оновіть змінні у
compose.yaml
(наприклад, назву бази даних та користувача/пароль для Postgres).
4. Запуск та перевірка
   Тепер ви можете переконатися, що все налаштовано правильно:

Запустити тести: ./gradlew test (використовує H2 в пам'яті).
Запустити сервер: ./gradlew bootRun (автоматично підніме контейнер з базою даних через Docker Compose, якщо запущено Docker).