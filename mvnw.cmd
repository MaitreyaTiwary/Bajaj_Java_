@ECHO OFF
SETLOCAL

SET WRAPPER_DIR=.mvn\wrapper
SET WRAPPER_JAR=%WRAPPER_DIR%\maven-wrapper.jar
SET WRAPPER_PROPS=%WRAPPER_DIR%\maven-wrapper.properties

IF NOT EXIST "%WRAPPER_JAR%" (
  IF NOT EXIST "%WRAPPER_DIR%" MKDIR "%WRAPPER_DIR%"
  REM Attempt 1: read wrapperUrl using findstr
  FOR /F "usebackq tokens=1,* delims==" %%A IN (`findstr /R "^wrapperUrl=" "%WRAPPER_PROPS%"`) DO (
    IF /I "%%~A"=="wrapperUrl" SET "WRAPPER_URL=%%~B"
  )
  REM Fallback: use PowerShell to read wrapperUrl robustly
  IF "%WRAPPER_URL%"=="" (
    FOR /F "usebackq delims=" %%U IN (`powershell -NoProfile -ExecutionPolicy Bypass -Command "(Get-Content -Raw '%WRAPPER_PROPS%') -split \"`n\" | Where-Object { $_ -match '^wrapperUrl=' } | ForEach-Object { ($_ -split '=',2)[1] }"`) DO (
      SET "WRAPPER_URL=%%U"
    )
  )
  IF "%WRAPPER_URL%"=="" (
    ECHO Failed to read wrapperUrl from %WRAPPER_PROPS%
    EXIT /B 1
  )
  POWERSHELL -NoProfile -ExecutionPolicy Bypass -Command "Invoke-WebRequest -UseBasicParsing -Uri '%WRAPPER_URL%' -OutFile '%WRAPPER_JAR%'"
  IF %ERRORLEVEL% NEQ 0 (
    ECHO Failed to download maven-wrapper.jar
    EXIT /B 1
  )
)

SET JAVA_EXE=java

"%JAVA_EXE%" -cp "%WRAPPER_JAR%" org.apache.maven.wrapper.MavenWrapperMain %*

ENDLOCAL
EXIT /B %ERRORLEVEL%


