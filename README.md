# Практическая работа №1 — Help Desk

Java 17, без Spring и сторонних библиотек.

## Запуск в IntelliJ IDEA
1. Распакуйте архив и откройте папку help-desk-oop.
2. В File → Project Structure установите Project SDK 17.
3. Если IDE не распознала папки, нажмите правой кнопкой на src/main/java → Mark Directory as → Sources Root, а src/test/java → Test Sources Root.
4. Откройте helpdesk/Main.java и нажмите Run main().
5. Для проверок запустите helpdesk/TicketTest.java из src/test/java.

## Запуск через терминал (Linux / macOS)
```bash
javac --release 17 -encoding UTF-8 -d out $(find src/main/java src/test/java -name '*.java')
java -Dfile.encoding=UTF-8 -cp out helpdesk.Main
java -Dfile.encoding=UTF-8 -cp out helpdesk.TicketTest
```

## Запуск через PowerShell (Windows)
```powershell
$files = Get-ChildItem src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac --release 17 -encoding UTF-8 -d out $files
java -cp out helpdesk.Main
java -cp out helpdesk.TicketTest
```
При проблемах с кириллицей установите UTF-8 в настройках терминала и IDE.

## Выполнено
- Обязательные задания 1–12 и итоговый сценарий.
- Уровень 1: №1–5.
- Уровень 2: №7–11.
- Уровень 3: №13, 14, 15; дополнительные проверки №20 (без JUnit, обычный main).
- Творческий вариант A: IT-служба университета.
- Email и Telegram имитируют отправку сообщением в консоли, реальных сетевых запросов нет.
- `output.txt` и `tests.txt` — фактические результаты запуска.

Проверено компилятором JDK 21 с `--release 17` и запуском на JDK 21. Для сдачи в IDE выберите JDK 17.
