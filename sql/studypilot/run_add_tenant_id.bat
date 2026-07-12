@echo off
echo 正在为 AI 模块表添加 tenant_id 列...
python "%~dp0add_tenant_id.py"
if %errorlevel% equ 0 (
    echo.
    echo 添加完成！请刷新页面重试。
) else (
    echo.
    echo 执行失败，请检查 MySQL 是否正在运行。
)
pause
