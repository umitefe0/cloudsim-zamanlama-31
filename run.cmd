@echo off
cd /d "%~dp0"
if exist "%ProgramFiles%\Android\Android Studio\jbr\bin\java.exe" set "JAVA_HOME=%ProgramFiles%\Android\Android Studio\jbr"
if defined JAVA_HOME set "PATH=%JAVA_HOME%\bin;%PATH%"
if exist proje31.jar (
  java -jar proje31.jar
) else (
  call mvn -q clean package
  if errorlevel 1 goto fail
  java -jar target\proje31.jar
)
if errorlevel 1 goto fail
echo 90 simulations completed. See results\runs.csv
pause
exit /b 0
:fail
echo Check JDK 21 and Maven, or download the release ZIP.
pause
exit /b 1
