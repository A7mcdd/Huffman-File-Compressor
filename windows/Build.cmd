@echo off
setlocal
cd /d "%~dp0.."
if not exist "%JAVA_HOME%\bin\jpackage.exe" set "JAVA_HOME=%USERPROFILE%\.jdks\liberica-full-21.0.12.1"
if not exist "%JAVA_HOME%\bin\jpackage.exe" (
 echo Set JAVA_HOME to a full JDK 21 folder and retry.
 exit /b 1
)
if exist "dist\HUFF" (
 echo Move the old dist\HUFF folder before rebuilding.
 exit /b 1
)
set "PATH=%JAVA_HOME%\bin;%PATH%"
call mvnw.cmd clean package
if errorlevel 1 exit /b 1
if not exist "target\HUFF.jar" (
 echo Expected target\HUFF.jar. Use the HUFF-Desktop pom.xml.
 exit /b 1
)
mkdir target\bundle
copy /Y target\HUFF.jar target\bundle\HUFF.jar >nul || exit /b 1
set "MODULES=java.desktop,java.logging,java.xml,java.scripting,java.prefs,jdk.unsupported,jdk.unsupported.desktop,jdk.charsets"
if exist "%JAVA_HOME%\jmods\javafx.controls.jmod" (
 set "MODULES=javafx.controls,java.desktop,jdk.charsets"
) else (
 call mvnw.cmd org.apache.maven.plugins:maven-dependency-plugin:3.8.1:copy-dependencies -DincludeScope=runtime -DoutputDirectory=target/bundle
 if errorlevel 1 exit /b 1
)
"%JAVA_HOME%\bin\jpackage.exe" --type app-image --dest dist --name HUFF --input target\bundle --main-jar HUFF.jar --main-class gui.Launcher --icon windows\HUFF.ico --add-modules "%MODULES%"
if errorlevel 1 exit /b 1
echo Created dist\HUFF\HUFF.exe
