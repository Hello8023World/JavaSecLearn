@echo off
chcp 65001 >nul
echo 正在初始化鉴权数据库 auth_demo...
"D:\phpstudy_pro\Extensions\MySQL5.7.26\bin\mysql.exe" -uroot -p123456 < "%~dp0sql\init.sql"
echo.
echo 数据库初始化完成。
pause
