/*
 * FixByteScreensaver.scr — переходник, который лежит в C:\Windows\System32.
 *
 * Окно «Параметры заставки» показывает только .scr из System32, а приложению jpackage
 * нужны рядом каталоги app\ и runtime\. Поэтому в System32 кладётся этот маленький
 * переходник, а само приложение ставится в Program Files. Переходник запускает
 * FixByteScreensaver.exe с теми же аргументами (/s, /c, /p <HWND>) и ждёт его завершения.
 *
 * Дочерний процесс помещается в Job-объект с KILL_ON_JOB_CLOSE: когда Windows завершает
 * .scr (например, при смене заставки в превью), Java-процесс гарантированно умирает вместе с ним.
 */
#include <windows.h>
#include <stdlib.h>
#include <wchar.h>

#define APP_REG_KEY L"Software\\FixByte\\Screensaver"
#define APP_REG_VALUE L"InstallDir"
#define APP_EXE_NAME L"FixByteScreensaver.exe"
#define APP_TITLE L"FixByte Screensaver"

static const wchar_t *skip_program_name(const wchar_t *cmd) {
    if (*cmd == L'"') {
        cmd++;
        while (*cmd && *cmd != L'"') {
            cmd++;
        }
        if (*cmd) {
            cmd++;
        }
    } else {
        while (*cmd && *cmd != L' ' && *cmd != L'\t') {
            cmd++;
        }
    }
    while (*cmd == L' ' || *cmd == L'\t') {
        cmd++;
    }
    return cmd;
}

/* В режиме превью сообщения об ошибках не показываем: окно превью маленькое и встроенное. */
static BOOL is_preview(const wchar_t *args) {
    return (args[0] == L'/' || args[0] == L'-') && (args[1] == L'p' || args[1] == L'P');
}

static void report_error(const wchar_t *args, const wchar_t *message) {
    if (!is_preview(args)) {
        MessageBoxW(NULL, message, APP_TITLE, MB_OK | MB_ICONERROR);
    }
}

int WINAPI wWinMain(HINSTANCE instance, HINSTANCE previous, PWSTR cmdLine, int showCommand) {
    (void) instance;
    (void) previous;
    (void) cmdLine;
    (void) showCommand;

    const wchar_t *args = skip_program_name(GetCommandLineW());

    wchar_t installDir[MAX_PATH];
    DWORD size = sizeof(installDir);
    LSTATUS status = RegGetValueW(HKEY_LOCAL_MACHINE, APP_REG_KEY, APP_REG_VALUE,
                                  RRF_RT_REG_SZ | RRF_SUBKEY_WOW6464KEY, NULL, installDir, &size);
    if (status != ERROR_SUCCESS) {
        report_error(args, L"FixByte Screensaver не установлен или установка повреждена.\n"
                           L"Переустановите программу.");
        return 1;
    }

    wchar_t exePath[MAX_PATH * 2];
    swprintf(exePath, sizeof(exePath) / sizeof(exePath[0]), L"%ls\\%ls", installDir, APP_EXE_NAME);
    if (GetFileAttributesW(exePath) == INVALID_FILE_ATTRIBUTES) {
        report_error(args, L"Не найден FixByteScreensaver.exe. Переустановите программу.");
        return 1;
    }

    size_t commandLength = wcslen(exePath) + wcslen(args) + 4;
    wchar_t *commandLine = (wchar_t *) malloc(commandLength * sizeof(wchar_t));
    if (commandLine == NULL) {
        return 1;
    }
    swprintf(commandLine, commandLength, L"\"%ls\" %ls", exePath, args);

    HANDLE job = CreateJobObjectW(NULL, NULL);
    if (job != NULL) {
        JOBOBJECT_EXTENDED_LIMIT_INFORMATION limits;
        ZeroMemory(&limits, sizeof(limits));
        limits.BasicLimitInformation.LimitFlags = JOB_OBJECT_LIMIT_KILL_ON_JOB_CLOSE;
        SetInformationJobObject(job, JobObjectExtendedLimitInformation, &limits, sizeof(limits));
    }

    STARTUPINFOW startup;
    ZeroMemory(&startup, sizeof(startup));
    startup.cb = sizeof(startup);
    PROCESS_INFORMATION process;
    ZeroMemory(&process, sizeof(process));

    /* Запускаем приостановленным, чтобы процесс и все его потомки попали в Job до старта. */
    if (!CreateProcessW(exePath, commandLine, NULL, NULL, FALSE, CREATE_SUSPENDED,
                        NULL, installDir, &startup, &process)) {
        free(commandLine);
        report_error(args, L"Не удалось запустить FixByteScreensaver.exe.");
        return 1;
    }
    free(commandLine);

    if (job != NULL) {
        AssignProcessToJobObject(job, process.hProcess);
    }
    /* Передаём право вывести окно на передний план, иначе заставка может не получить фокус клавиатуры. */
    AllowSetForegroundWindow(ASFW_ANY);
    ResumeThread(process.hThread);
    CloseHandle(process.hThread);

    WaitForSingleObject(process.hProcess, INFINITE);
    DWORD exitCode = 0;
    GetExitCodeProcess(process.hProcess, &exitCode);
    CloseHandle(process.hProcess);
    if (job != NULL) {
        CloseHandle(job);
    }
    return (int) exitCode;
}
