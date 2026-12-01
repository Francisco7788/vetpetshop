@echo off
rem Roda o menu do petshop (compila antes, se ainda nao compilou).
cd /d %~dp0
if not exist out (
  echo Rode compilar.bat primeiro.
  exit /b 1
)
java -cp out br.com.petshop.apresentacao.Main
