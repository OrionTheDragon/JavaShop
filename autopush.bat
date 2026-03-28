@echo off
chcp 65001 >nul
setlocal enabledelayedexpansion
title Auto Git Push

cd /d "C:\Users\Ryzen\IdeaProjects\Shop" || (
    echo Не удалось перейти в папку проекта.
    pause
    exit /b 1
)

:loop
cls
echo ============================================
echo   [AUTO PUSH] %date% %time%
echo ============================================

set "HAS_CHANGES="

for /f "usebackq delims=" %%i in (`git status --porcelain`) do (
    set "line=%%i"
    set "fname=!line:~3!"
    if /I not "!fname!"=="autopush.log" if /I not "!fname!"=="autopush.bat" (
        set "HAS_CHANGES=1"
    )
)

if defined HAS_CHANGES (
    echo Изменения найдены. Коммитим...
    git add .
    git reset -- autopush.log autopush.bat
    git commit -m "Auto-commit at %date% %time%"
    git push origin main
    echo --- Изменения отправлены ---
) else (
    echo Изменений нет.
)

echo Ожидаю 30 секунд перед следующим циклом...
timeout /t 30
goto loop