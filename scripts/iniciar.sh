#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
if [ ! -f .env ]; then echo 'Copie .env.example para .env e configure os segredos'; exit 1; fi
set -a
# Arquivo local controlado pelo usuário (não execute .env de fontes desconhecidas).
source .env
set +a
mvn spring-boot:run -Dspring-boot.run.profiles=dev
