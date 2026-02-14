@rem Gradle wrapper for TSmath (Windows)
@rem Open project in Android Studio to generate gradle-wrapper.jar if missing.

@if "%DEBUG%"=="" @echo off

set DIRNAME=%~dp0
if "%DIRNAME%"=="" set DIRNAME=.
set APP_BASE_NAME=%~n0
set APP_HOME=%DIRNAME%

@rem Find java.exe
if defined JAVA_HOME goto findJavaFromJavaHome
set JAVA_EXE=java.exe
%JAVA_EXE% -version >NUL 2>&1
if %ERRORLEVEL% equ 0 goto execute
echo ERROR: JAVA_HOME is not set and no 'java' command could be found.
goto fail

:findJavaFromJavaHome
set JAVA_HOME=%JAVA_HOME:"=%
set JAVA_EXE=%JAVA_HOME%/bin/java.exe
if exist "%JAVA_EXE%" goto execute
echo ERROR: JAVA_HOME is set but %JAVA_EXE% was not found.
goto fail

:execute
if not exist "%APP_HOME%\gradle\wrapper\gradle-wrapper.jar" (
    echo Gradle wrapper JAR not found. Open the project in Android Studio to sync, or run: gradle wrapper
    goto fail
)
"%JAVA_EXE%" %DEFAULT_JVM_OPTS% -jar "%APP_HOME%\gradle\wrapper\gradle-wrapper.jar" %*
goto end

:fail
exit /b 1

:end
exit /b 0
