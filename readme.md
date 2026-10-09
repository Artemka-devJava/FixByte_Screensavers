# FixByte Screensaver 2.0 (Windows 10/11)

Экранная заставка на Java: логотип летает по экрану и отскакивает от краёв.

## Установка (для пользователя)

Запустите `FixByteScreensaver-Setup-2.0.exe` → подтвердите запрос UAC → «Установить». Всё.

- Приложение ставится в `C:\Program Files\FixByte\Screensaver`, а в `C:\Windows\System32` кладётся
  маленький переходник `FixByteScreensaver.scr` — поэтому заставка появляется в списке окна
  «Параметры экранной заставки» (Windows показывает там только `.scr` из `System32`).
- Заставка сразу становится активной (если интервал не был задан — включается через 10 минут простоя).
- В меню «Пуск» появляется папка **FixByte Screensaver**: «Настройки заставки», «Запустить заставку», «Удалить».
- Удаление — через «Параметры → Приложения» или ярлык «Удалить». Деинсталлятор отключает заставку,
  только если активна именно FixByte.
- Установщик сам удаляет старые версии: раннюю (файлы `app`/`runtime` прямо в `System32`) и пользовательскую
  сборку 2.0 из `%LOCALAPPDATA%`. Повторный запуск установщика обновляет установку поверх.

## Возможности

- Полноэкранный режим `/s` на всех мониторах.
- Превью `/p <HWND>` в окне «Параметры заставки» Windows (JNA + `SetParent`).
- Окно настроек `/c` с живым превью:
  - скорость логотипа;
  - порог сдвига мыши для выхода;
  - фон: сплошной цвет (палитра) или картинка (растягивается на весь экран с обрезкой краёв);
  - логотип: свой файл (PNG/JPG/GIF/BMP) или стандартный;
  - показ/скрытие подсказки выхода.
- Выход по клавише, клику, потере фокуса или заметному сдвигу мыши.
- Размер логотипа и скорость пересчитываются от размера экрана, поэтому превью выглядит как уменьшенный экран.

Настройки хранятся в `Preferences` (реестр `HKCU\Software\JavaSoft\Prefs\fixbyte\screensaver`).
Выбранные картинки копируются в `%APPDATA%\FixByte\Screensaver` (`logo.png`, `background.jpg`),
поэтому заставка не ломается, если исходный файл переместить или удалить.

## Сборка установщика (для разработчика)

Нужны JDK 17+ (с `jpackage`), Maven, MinGW-w64 (`gcc` + `windres`, для переходника `.scr`) и Inno Setup 6+:

```powershell
scoop install mingw
scoop bucket add extras
scoop install inno-setup
```

```powershell
scripts\build-installer.ps1
```

Результат — `dist\FixByteScreensaver-Setup-<версия>.exe`. Скрипт:
1. собирает jar и запускает тесты (`mvn clean package`);
2. через `jpackage` собирает app-image с урезанным runtime (`dist\FixByteScreensaver\`);
3. собирает переходник `dist\FixByteScreensaver.scr` из `native\scr-stub` (имя в списке заставок, иконка, версия);
4. компилирует `installer\FixByteScreensaver.iss` в один exe.

Версия берётся из `pom.xml` — поменять её достаточно там.

## Разработка

```powershell
mvn clean package          # сборка + unit-тесты (JUnit 5)
scripts\build-scr.ps1      # только app-image и dist\FixByteScreensaver.scr, без установщика
```

Запуск из jar:

```powershell
scripts\launch-screensaver.ps1 -Mode /s
scripts\launch-screensaver.ps1 -Mode /c
scripts\launch-screensaver.ps1 -Mode /p -PreviewHandle 12345
```

```bat
scripts\launch-screensaver.cmd /s
scripts\launch-screensaver.cmd /c
scripts\launch-screensaver.cmd /p 12345
```
