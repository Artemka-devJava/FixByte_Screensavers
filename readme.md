# FixByte Screensaver (Windows 11)

Java-реализация экранной заставки с базовым стандартным поведением Windows.

## Что реализовано

- Режим запуска заставки: `/s` (полноэкранный режим).
- Режим настроек: `/c` (открывается диалог настроек).
- Режим превью: `/p <HWND>` с нативным встраиванием в окно Windows (JNA + `SetParent`).
- Выход из полноэкранной заставки по клавише, клику, потере фокуса или заметному сдвигу мыши.
- Сохранение пользовательских настроек в `Preferences`.
- Сборка `.scr`-дистрибутива через `jpackage`.

## Настройки

- Скорость движения логотипа.
- Порог сдвига мыши для выхода (в пикселях).
- Показ/скрытие подсказки выхода.

## Сборка

```powershell
mvn clean package
```

После сборки создается `target/Screensaver-1.0-SNAPSHOT-all.jar` (включая зависимости).

## Запуск

```powershell
# Полноэкранная заставка
java -jar target/Screensaver-1.0-SNAPSHOT-all.jar /s

# Окно настроек
java -jar target/Screensaver-1.0-SNAPSHOT-all.jar /c

# Превью (пример HWND)
java -jar target/Screensaver-1.0-SNAPSHOT-all.jar /p 12345
```

## Скрипты запуска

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

## Сборка .scr

```powershell
scripts\build-scr.ps1
```

Результат:
- `dist/FixByteScreensaver/FixByteScreensaver.exe`
- `dist/FixByteScreensaver.scr`

## Установка .scr

```powershell
scripts\install-scr.ps1
```

Скрипт копирует `dist/FixByteScreensaver.scr` в `C:\Windows\System32\FixByteScreensaver.scr` и также копирует
`dist/FixByteScreensaver/app` + `dist/FixByteScreensaver/runtime` в `C:\Windows\System32`.

Это нужно, потому что launcher от `jpackage` ищет `FixByteScreensaver.cfg` по пути `%APPDIR%\app\FixByteScreensaver.cfg`.

