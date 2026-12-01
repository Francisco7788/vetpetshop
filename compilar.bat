@echo off
rem Compila o projeto (Java 8 ou superior) e roda as demonstracoes.
cd /d %~dp0
if not exist out mkdir out
dir /s /b src\*.java > .sources.txt
javac -encoding UTF-8 -d out @.sources.txt
echo --- Demonstracao: TesteEntidades ---
java -cp out br.com.petshop.teste.TesteEntidades
echo.
echo --- Demonstracao: TesteAgendamento ---
java -cp out br.com.petshop.teste.TesteAgendamento
echo.
echo --- Demonstracao: TesteVenda ---
java -cp out br.com.petshop.teste.TesteVenda
echo.
echo --- Demonstracao: TesteAtendimento ---
java -cp out br.com.petshop.teste.TesteAtendimento
echo.
echo --- Demonstracao: TestePersistencia ---
java -cp out br.com.petshop.teste.TestePersistencia
