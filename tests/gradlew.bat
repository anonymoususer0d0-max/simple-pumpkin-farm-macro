@echo off
setlocal
set DIR=%~dp0
if not defined JAVA_HOME goto findJavaFromJavaHome
set JAVA_EXE=%JAVA_HOME%\bin\java.exe
if exist %JAVA_EXE% goto init
:findJavaFromJavaHome
set JAVA_EXE=java.exe
:findJava
if not exist %JAVA_EXE% (
  echo ERROR: JAVA_HOME is not set and no 'java' command could be found in your PATH.
  exit /b 1
)
:init
"%JAVA_EXE%" %JAVA_OPTS% -classpath "%DIR%gradle\wrapper\gradle-wrapper.jar" org.gradle.wrapper.GradleWrapperMain %*
