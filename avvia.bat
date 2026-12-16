@echo off
setlocal
cd /d "%~dp0"

call "%~dp0mvnw.cmd" test
if errorlevel 1 (
    echo [ERRORE] Compilazione o test falliti. Verifica che JDK 1.8 sia installato.
    pause
    exit /b 1
)

call "%~dp0mvnw.cmd" exec:java "-Dexec.mainClass=it.unisa.diem.ingsoft.progettogruppo2.unibook.UniBookApp" "-Dexec.cleanupDaemonThreads=false"
endlocal
