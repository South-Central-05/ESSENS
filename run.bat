@echo off
setlocal
cd /d "%~dp0"
set "ESSENS_JAVA=java"
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\java.exe" set "ESSENS_JAVA=%JAVA_HOME%\bin\java.exe"
if exist "%USERPROFILE%\.jdks\openjdk-27.0.1.0.3\bin\java.exe" set "ESSENS_JAVA=%USERPROFILE%\.jdks\openjdk-27.0.1.0.3\bin\java.exe"
"%ESSENS_JAVA%" -jar ESSENS.jar
pause
