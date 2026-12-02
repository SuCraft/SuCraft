@echo off
setlocal

REM Start Minecraft proxy
start "Minecraft proxy" bash -lc "cd '%~dp0minecraft-proxy' && ./start_without_screen.sh"

REM Start Minecraft server
start "Minecraft server" bash -lc "cd '%~dp0minecraft-server' && ./start_without_screen.sh"

endlocal
