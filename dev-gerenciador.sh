#!/bin/bash
cd gerenciador-atualizacoes && ./gradlew installDist && cd ..
docker compose run gerenciador