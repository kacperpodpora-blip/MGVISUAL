@echo off
cd /d "%~dp0"
call gradlew.bat build
if errorlevel 1 (
  echo.
  echo Budowanie sie nie udalo. Skopiuj blad i wyslij go do poprawki.
) else (
  echo.
  echo Gotowe! Mod jest w folderze build\libs
)
pause
