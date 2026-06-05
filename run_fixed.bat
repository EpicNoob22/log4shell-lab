@echo off
echo ================================================
echo  ETAPE 3 — Compilation de l'app corrigee
echo ================================================
cd fixed
call mvn clean package -q
if errorlevel 1 (
    echo [ERREUR] Compilation echouee.
    pause
    exit /b 1
)
echo [OK] Compilation reussie

echo.
echo ================================================
echo  ETAPE 4 — Lancement de l'app corrigee
echo  URL : http://localhost:8081
echo  CTRL+C pour arreter
echo ================================================
echo.
java -DLOG4J_FORMAT_MSG_NO_LOOKUPS=true -jar target\fixed-app.jar
pause
