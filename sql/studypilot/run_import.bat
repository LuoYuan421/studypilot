@echo off
echo 正在导入 AI 模块数据库表...
python "%~dp0import_ai_tables.py"
if %errorlevel% equ 0 (
    echo.
    echo 导入完成！请重启后端服务。
) else (
    echo.
    echo 导入失败，请检查 MySQL 是否正在运行。
)
pause