@echo off
chcp 65001 >nul
setlocal enabledelayedexpansion

echo ============================================
echo   Java 鉴权方式大全 - 停止全部项目服务
echo   按端口 8081~8100 精确关闭对应 Java 进程
echo ============================================
echo.

set /a killed=0

rem 遍历 8081~8100 端口，找到 LISTENING 的 PID 并结束
for /l %%p in (8081,1,8100) do (
    set "pid="
    rem 从 netstat 结果中提取该端口 LISTENING 行的 PID（最后一列）
    for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":%%p " ^| findstr "LISTENING"') do (
        if not defined pid set "pid=%%a"
    )
    if defined pid (
        rem 校验 PID 对应进程是 java.exe，避免误杀其它程序
        set "pname="
        for /f "tokens=1" %%n in ('tasklist /fi "PID eq !pid!" /nh 2^>nul ^| findstr /i "java.exe"') do set "pname=%%n"
        if /i "!pname!"=="java.exe" (
            taskkill /PID !pid! /F >nul 2>&1
            if !errorlevel! equ 0 (
                echo   端口 %%p 进程 !pid! 已停止
                set /a killed+=1
            )
        ) else (
            echo   端口 %%p 被进程 !pid! 占用（非 java.exe），已跳过
        )
    )
)

echo.
echo 共停止 !killed! 个服务进程。

rem 可选：同时停止所有 spring-boot 相关 java 进程（取消下一行注释即可启用）
rem taskkill /F /IM java.exe /FI "WINDOWTITLE eq *-servlet*" >nul 2>&1

pause
