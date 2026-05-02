@echo off
chcp 65001 >nul
title 拼图游戏
echo 编译中...
javac -encoding UTF-8 *.java 2>nul
if %errorlevel% equ 0 (
    echo 编译成功！正在启动游戏...
    java Main
) else (
    echo 编译失败！请检查错误信息
    pause
)
