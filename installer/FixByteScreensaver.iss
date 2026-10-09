; Установщик FixByte Screensaver. Собирается скриптом scripts\build-installer.ps1:
;   iscc /DAppVersion=<версия> installer\FixByteScreensaver.iss
;
; Окно «Параметры заставки» показывает только .scr из System32, поэтому:
;   - приложение (app-image jpackage) ставится в Program Files;
;   - в System32 кладётся маленький переходник FixByteScreensaver.scr (native\scr-stub),
;     который находит приложение по HKLM\Software\FixByte\Screensaver\InstallDir.
; Запись в System32 требует прав администратора (один запрос UAC).

#ifndef AppVersion
  #define AppVersion "2.0"
#endif

#define AppName "FixByte Screensaver"
#define AppExeName "FixByteScreensaver"
#define AppId "6C66673D-3194-49BD-B699-E594BC10B07F"
#define DistDir "..\dist"
#define AppImageDir "..\dist\FixByteScreensaver"

[Setup]
AppId={{{#AppId}}
AppName={#AppName}
AppVersion={#AppVersion}
AppVerName={#AppName} {#AppVersion}
AppPublisher=FixByte
VersionInfoVersion={#AppVersion}
DefaultDirName={autopf}\FixByte\Screensaver
DisableDirPage=yes
DisableProgramGroupPage=yes
DisableReadyPage=yes
PrivilegesRequired=admin
UsedUserAreasWarning=no
ArchitecturesAllowed=x64compatible
ArchitecturesInstallIn64BitMode=x64compatible
OutputDir={#DistDir}
OutputBaseFilename=FixByteScreensaver-Setup-{#AppVersion}
SetupIconFile=..\src\main\resources\icon.ico
UninstallDisplayIcon={app}\{#AppExeName}.exe
UninstallDisplayName={#AppName}
Compression=lzma2/max
SolidCompression=yes
WizardStyle=modern
CloseApplications=yes

[Languages]
Name: "russian"; MessagesFile: "compiler:Languages\Russian.isl"

[InstallDelete]
; При обновлении убираем старые app/runtime целиком, чтобы не оставались устаревшие jar и библиотеки.
Type: filesandordirs; Name: "{app}\app"
Type: filesandordirs; Name: "{app}\runtime"
; Версии до 1.1.0 копировали app/runtime прямо в System32. Удаляем, только если там наш маркер.
Type: filesandordirs; Name: "{sys}\app"; Check: HasLegacyApp
Type: filesandordirs; Name: "{sys}\runtime"; Check: HasLegacyRuntime

[Files]
Source: "{#AppImageDir}\*"; DestDir: "{app}"; Flags: ignoreversion recursesubdirs createallsubdirs
; Старый .scr из ранних версий бывает помечен «только для чтения».
Source: "{#DistDir}\{#AppExeName}.scr"; DestDir: "{sys}"; Flags: ignoreversion overwritereadonly uninsremovereadonly

[Registry]
Root: HKLM; Subkey: "Software\FixByte\Screensaver"; ValueType: string; ValueName: "InstallDir"; ValueData: "{app}"; Flags: uninsdeletekey
Root: HKLM; Subkey: "Software\FixByte"; Flags: uninsdeletekeyifempty

[Icons]
Name: "{autoprograms}\{#AppName}\Настройки заставки"; Filename: "{app}\{#AppExeName}.exe"; Parameters: "/c"
Name: "{autoprograms}\{#AppName}\Запустить заставку"; Filename: "{app}\{#AppExeName}.exe"; Parameters: "/s"
Name: "{autoprograms}\{#AppName}\Удалить {#AppName}"; Filename: "{uninstallexe}"

[Run]
Filename: "{app}\{#AppExeName}.exe"; Parameters: "/c"; Description: "Открыть настройки заставки (фон, логотип, скорость)"; Flags: postinstall nowait skipifsilent runasoriginaluser
Filename: "control.exe"; Parameters: "desk.cpl,,@screensaver"; Description: "Открыть «Параметры заставки» Windows"; Flags: postinstall nowait skipifsilent unchecked runasoriginaluser

[Code]
const
  DesktopKey = 'Control Panel\Desktop';
  UninstallKey = 'Software\Microsoft\Windows\CurrentVersion\Uninstall\{{#AppId}}_is1';
  SPI_SETSCREENSAVEACTIVE = $0011;
  SPIF_UPDATEINIFILE_SENDCHANGE = $0003;

function SystemParametersInfo(uiAction, uiParam, pvParam, fWinIni: Cardinal): Boolean;
  external 'SystemParametersInfoW@user32.dll stdcall';

function ScrPath(): String;
begin
  Result := ExpandConstant('{sys}\{#AppExeName}.scr');
end;

var
  LegacyApp: Boolean;
  LegacyRuntime: Boolean;

// Признаки старой установки вычисляем один раз до удаления: после удаления System32\app
// маркер пропадает, и проверка для runtime дала бы неверный ответ.
procedure DetectLegacySystem32Install();
var
  Sys: String;
begin
  Sys := ExpandConstant('{sys}');
  LegacyApp := FileExists(Sys + '\app\{#AppExeName}.cfg');
  { Каталог runtime с лаунчером Java рядом с нашим .scr — это runtime от jpackage старой версии. }
  LegacyRuntime := FileExists(Sys + '\runtime\bin\jli.dll')
    and (LegacyApp or FileExists(Sys + '\{#AppExeName}.scr'));
end;

function HasLegacyApp(): Boolean;
begin
  Result := LegacyApp;
end;

function HasLegacyRuntime(): Boolean;
begin
  Result := LegacyRuntime;
end;

function IsOurScreensaver(const Value: String): Boolean;
begin
  Result := (CompareText(Value, ScrPath()) = 0) or (CompareText(Value, GetShortName(ScrPath())) = 0);
end;

{ Версия 2.0 первой сборки ставилась в профиль пользователя (без UAC). Удаляем её,
  чтобы не было двух установок и двух записей в «Приложениях». }
function PrepareToInstall(var NeedsRestart: Boolean): String;
var
  UninstallString: String;
  ResultCode: Integer;
begin
  Result := '';
  DetectLegacySystem32Install();
  if RegQueryStringValue(HKCU, UninstallKey, 'UninstallString', UninstallString) then
    Exec(RemoveQuotes(UninstallString), '/VERYSILENT /SUPPRESSMSGBOXES /NORESTART', '',
      SW_HIDE, ewWaitUntilTerminated, ResultCode);
end;

procedure ActivateScreensaver();
var
  Timeout: String;
begin
  RegWriteStringValue(HKCU, DesktopKey, 'SCRNSAVE.EXE', ScrPath());
  RegWriteStringValue(HKCU, DesktopKey, 'ScreenSaveActive', '1');
  if not RegQueryStringValue(HKCU, DesktopKey, 'ScreenSaveTimeOut', Timeout) or (Timeout = '') or (Timeout = '0') then
    RegWriteStringValue(HKCU, DesktopKey, 'ScreenSaveTimeOut', '600');
  SystemParametersInfo(SPI_SETSCREENSAVEACTIVE, 1, 0, SPIF_UPDATEINIFILE_SENDCHANGE);
end;

{ Снимаем регистрацию, только если активна именно наша заставка. }
procedure DeactivateScreensaver();
var
  Current: String;
begin
  if not RegQueryStringValue(HKCU, DesktopKey, 'SCRNSAVE.EXE', Current) then
    exit;
  if not IsOurScreensaver(Current) then
    exit;
  RegDeleteValue(HKCU, DesktopKey, 'SCRNSAVE.EXE');
  RegWriteStringValue(HKCU, DesktopKey, 'ScreenSaveActive', '0');
  SystemParametersInfo(SPI_SETSCREENSAVEACTIVE, 0, 0, SPIF_UPDATEINIFILE_SENDCHANGE);
end;

procedure CurStepChanged(CurStep: TSetupStep);
begin
  if CurStep = ssPostInstall then
    ActivateScreensaver();
end;

procedure CurUninstallStepChanged(CurUninstallStep: TUninstallStep);
begin
  { usUninstall — до удаления файлов: .scr ещё существует, и короткий путь вычисляется. }
  if CurUninstallStep = usUninstall then
    DeactivateScreensaver();
end;
