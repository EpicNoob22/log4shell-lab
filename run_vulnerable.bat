@echo off
echo ================================================
echo  ETAPE 1 — Compilation de l'app vulnerable
echo ================================================
cd app
call mvn clean package -q
if errorlevel 1 (
    echo [ERREUR] Compilation echouee. Maven est-il installe ?
    echo Telecharge : https://maven.apache.org/download.cgi
    pause
    exit /b 1
)
echo [OK] Compilation reussie

echo.
echo ================================================
echo  ETAPE 2 — Lancement de l'app vulnerable
echo  URL : http://localhost:8080
echo  CTRL+C pour arreter
echo ================================================
echo.
java -jar target\vulnerable-app.jar
pause
