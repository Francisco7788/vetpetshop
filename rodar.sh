#!/bin/bash
# Roda o menu do petshop (compila antes, se ainda não compilou).
# Na primeira execução: chmod +x rodar.sh
set -e
cd "$(dirname "$0")"
if [ ! -d out ]; then
  echo 'Rode ./compilar.sh primeiro (ou compile: javac -encoding UTF-8 -d out $(find src -name "*.java"))'
  exit 1
fi
exec java -cp out br.com.petshop.apresentacao.Main
