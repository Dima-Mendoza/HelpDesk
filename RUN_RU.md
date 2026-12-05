# Запуск практической работы №2 на Arch Linux

## 1. Установка

Если пакетов нет, установи их (на Arch избегай частичных обновлений):

```bash
sudo pacman -Syu postgresql jdk17-openjdk maven tree
sudo archlinux-java set java-17-openjdk
java -version
mvn -version
```

Только если PostgreSQL ещё не был инициализирован (проверь `/var/lib/postgres/data/PG_VERSION`):

```bash
sudo -iu postgres initdb -D /var/lib/postgres/data --locale=C.UTF-8 --encoding=UTF8 --auth-local=peer --auth-host=scram-sha-256
```

Не выполняй initdb повторно и не удаляй существующий каталог данных.

```bash
sudo systemctl enable --now postgresql
sudo -iu postgres psql -c 'SELECT version();'
```

## 2. База и отдельный пользователь

```bash
sudo -iu postgres psql
```

Внутри psql (только первый раз):

```sql
CREATE ROLE helpdesk_app WITH LOGIN;
\password helpdesk_app
CREATE DATABASE helpdesk_db OWNER helpdesk_app ENCODING 'UTF8';
\q
```

Команда `\password` попросит ввести свой пароль дважды. Не публикуй его. Если роль или база уже существуют, не создавай их повторно. Используй отдельную учебную БД, не производственную.

## 3. Создание таблиц и тестовых данных

Перейди в распакованную папку `helpdesk-jdbc`, где лежит `pom.xml`.

```bash
psql -h localhost -U helpdesk_app -d helpdesk_db -v ON_ERROR_STOP=1 -f sql/01_schema.sql
psql -h localhost -U helpdesk_app -d helpdesk_db -v ON_ERROR_STOP=1 -f sql/02_seed.sql
psql -h localhost -U helpdesk_app -d helpdesk_db -c 'SELECT current_database(), current_user;'
```

Первый файл запускать один раз. Второй можно запускать повторно без дублей исходных записей. Пароль вводится в приглашении psql. Если сервер ранее настроен на trust, для проверки пароля используй scram-sha-256 в правилах host файла pg_hba.conf; не ослабляй существующую аутентификацию.

## 4. Запуск Java

В том же терминале (bash/zsh):

```bash
printf 'DB password: '; read -rs DB_PASSWORD; echo; export DB_PASSWORD
mvn compile exec:java
```

При необходимости `export DB_USER=helpdesk_app` и `export DB_URL=jdbc:postgresql://localhost:5432/helpdesk_db` (это значения по умолчанию). Для IntelliJ можно открыть pom.xml как Maven-проект и задать переменную DB_PASSWORD в Run Configuration, не сохраняя её в Git.

При повторном запуске стандартного сценария появится новая заявка. Для проверки сохранения данных без новых INSERT:

```bash
mvn exec:java -Dexec.args=list
```

Сравни id заявки с предыдущим запуском: запись должна быть CLOSED.

## 5. Проверки

```bash
mvn test-compile exec:java -Dexec.mainClass=helpdesk.TransitionChecks -Dexec.classpathScope=test
mvn test-compile exec:java -Dexec.mainClass=helpdesk.IntegrationChecks -Dexec.classpathScope=test
```

Первый тест проверяет 25 комбинаций статусов без БД. Второй запускается на учебной БД после seed. Он специально вызывает ошибку внешнего ключа после UPDATE, затем проверяет, что статус и история не изменились. Временные данные удаляются. Тесты не запускаются автоматически командой `mvn test`: это простые main-классы без JUnit.

## 6. Скриншоты в отчёт

В корне проекта: `tree -I 'target|out|.git|.idea'`.

В psql:

```bash
psql -h localhost -U helpdesk_app -d helpdesk_db
```

```sql
\pset pager off
SELECT version();
SELECT current_database(), current_user;
\dt
SELECT id, name, email, role FROM users;
SELECT id, name, default_priority, active FROM categories;
SELECT id, title, status, priority, customer_id, assignee_id FROM tickets ORDER BY id;
SELECT * FROM ticket_status_history ORDER BY id;
SELECT id, ticket_id, author_id, text, internal FROM ticket_comments ORDER BY id;
\q
```

Сделай также скриншоты первого Java-запуска (жизненный цикл, комментарии, JOIN), повторного запуска list и теста ROLLBACK. Полные отчёты: `psql -h localhost -U helpdesk_app -d helpdesk_db -f sql/03_reports.sql`.

## 7. GitHub

README.md уже на английском для инженерного портфолио. Проект продолжает первую работу, но схема и Java-код заменяют старое хранение в памяти. Старые заявки из ArrayList не мигрируются (они не сохранялись). Можно сохранить первую работу отдельным коммитом/веткой, а вторую — новой веткой или репозиторием. Не добавляй локальные пароли, `.env`, `target/`, личный отчёт и скриншоты с секретами.

В новом пустом репозитории:

```bash
git init -b main
git add .
git commit -m "feat: persist help desk data with PostgreSQL and JDBC"
git remote add origin <URL-твоего-репозитория>
git push -u origin main
```

Если продолжаешь существующий репозиторий, не выполняй git init или remote add повторно. Сохрани старую версию коммитом, создай ветку `git switch -c practice2-postgresql`, замени старые `src/` и файлы проекта новой версией (сохрани `.git/`), затем git add -A, commit и push -u origin practice2-postgresql.

## 8. Ошибки

- Connection refused: проверь `systemctl status postgresql`.
- password authentication failed: проверь пароль роли, DB_PASSWORD и DB_USER.
- relation does not exist: проверь базу и выполнение 01_schema.sql.
- Maven dependency error: проверь интернет, Maven Central и версии JDK/Maven.
- duplicate key: база уже заполнена; не запускай схему повторно.

Источники: методичка №2, https://wiki.archlinux.org/title/PostgreSQL, https://jdbc.postgresql.org/.
