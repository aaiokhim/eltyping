# ElTyping — портативная версия для преподавателей (Windows x64)

Этот набор **не содержит готовый `.exe`**. Он добавляет в проект сценарий сборки, который на Windows создаст папку `ElTyping` с `ElTyping.exe` и ZIP-архив для преподавателей. Java, Git и Gradle **не нужны преподавателям** — только разработчику при сборке.

## Как использовать

1. Распакуй этот архив **поверх корня актуального репозитория ElTyping** (рядом с `gradlew.bat` должна появиться папка `tools`). Не заменяй исходники из `app/` и `core/` — в этом архиве их нет.
2. На **Windows 11 x64** открой PowerShell в корне проекта. Нужен **JDK 21**; если в терминале по умолчанию Java 8, скрипт попытается найти JDK 21 в `%USERPROFILE%\.jdks`.
3. Выполни:

   ```powershell
   powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\tools\build-portable.ps1
   ```

   Это разрешение действует **только на этот запуск** PowerShell. Запускай скрипты лишь из доверенных источников. При первом запуске Gradle потребуется интернет для загрузки зависимостей.
4. После успешной сборки в проекте появятся:

   ```text
   dist/
   ├── ElTyping/
   │   ├── ElTyping.exe
   │   ├── app/                   # JAR, JavaFX, Tolk DLL, лицензии
   │   ├── runtime/               # Java 21 Runtime
   │   └── README_FOR_TESTERS.txt
   └── ElTyping-0.1.0-alpha-windows-x64.zip
   ```

5. **Проверь локально** `dist\ElTyping\ElTyping.exe` на Windows **вне IntelliJ**: запуск, выбор курса, упражнение, клавиши, NVDA, выход. Затем распакуй ZIP в другое место и проверь EXE ещё раз. После этого отправляй преподавателям **только ZIP**.

## Что делает сценарий

- Выполняет `gradlew.bat clean build :app:installDist --no-daemon`, включая тесты.
- Берёт все JAR из `app/build/install/app/lib`: `app`, `core`, JavaFX для Windows и прочие зависимости.
- Добавляет `Tolk.dll`, `nvdaControllerClient64.dll` и тексты лицензий. Для надёжного поиска DLL в Windows копирует обе DLL и рядом с EXE.
- Через **JDK 21 `jpackage --type app-image`** создаёт Windows `.exe` и упакованную Java Runtime. Устанавливать WiX не требуется, поскольку **это не установщик**.
- Задаёт `-Deltyping.tolk=true` и `-Djava.library.path=$APPDIR/native` для речевого вывода через Tolk.
- Запаковывает целиком папку приложения в ZIP.

## Важные ограничения текущей альфы

- Данные сейчас в памяти: **результаты, профиль и настройки не сохраняются после закрытия приложения**.
- Вход по email/коду в прототипе — демонстрационный, настоящие письма не отправляются.
- Портативный ZIP рассчитан на **Windows x64** и нуждается в ручной проверке на Windows с NVDA/Экранным диктором.
- Копировать только `.exe` без соседних `app/` и `runtime/` **нельзя**.
- Если неподписанный `.exe` вызывает предупреждение Windows, перед запуском надо проверить происхождение файла. Подпись кода в этот этап не входит.
- Создание ZIP и успешные JUnit-тесты **не заменяют** тестирование доступности с учителями.

## Если возникла ошибка

- `JDK 21 ... not found`: установи JDK 21 и выставь `$env:JAVA_HOME` на каталог JDK.
- `Tolk.jar is missing`: проверь `core/libs/Tolk.jar` и конфигурацию `core/build.gradle.kts`.
- `Windows JavaFX graphics JAR missing`: сборку нужно запускать именно в Windows, не в WSL.
- Если `.exe` не открывается или NVDA молчит: **не отправляй ZIP преподавателям**. Для диагностики сначала проверь `gradlew.bat :app:run`, затем содержимое `dist/ElTyping/app/ElTyping.cfg` и наличие DLL в `app/native/`.

## Про изменение версий

Версию можно передать параметром, например:

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\tools\build-portable.ps1 -Version 0.1.1
```

Скрипт не выполняет Git-команды и не меняет код `core` или `app`.
