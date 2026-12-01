#!/bin/bash
# Compila o projeto (Java 8 ou superior) e roda as demonstrações.
# Na primeira execução: chmod +x compilar.sh
set -e
cd "$(dirname "$0")"
mkdir -p out
find src -name '*.java' > .sources.txt
javac -encoding UTF-8 -d out @.sources.txt
echo '--- Demonstração: TesteEntidades ---'
java -cp out br.com.petshop.teste.TesteEntidades
echo
echo '--- Demonstração: TesteAgendamento ---'
java -cp out br.com.petshop.teste.TesteAgendamento
echo
echo '--- Demonstração: TesteVenda ---'
java -cp out br.com.petshop.teste.TesteVenda
echo
echo '--- Demonstração: TesteAtendimento ---'
java -cp out br.com.petshop.teste.TesteAtendimento
echo
echo '--- Demonstração: TestePersistencia ---'
java -cp out br.com.petshop.teste.TestePersistencia
