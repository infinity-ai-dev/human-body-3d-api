#!/bin/bash

# Script de Diagnóstico VPS - LIDFE 3D API
# Execute este script NO SERVIDOR VPS

echo "╔══════════════════════════════════════════════════════════╗"
echo "║   Diagnóstico - LIDFE 3D API Stack                      ║"
echo "╚══════════════════════════════════════════════════════════╝"
echo ""

echo "🔍 1. Verificando serviços Docker Swarm..."
docker service ls
echo ""

echo "🔍 2. Status da stack lidfe-3d-api..."
docker service ps lidfe-3d-api_api --no-trunc
echo ""

echo "🔍 3. Logs do serviço (últimas 50 linhas)..."
docker service logs --tail 50 lidfe-3d-api_api
echo ""

echo "🔍 4. Verificando rede network_public..."
docker network inspect network_public | grep -A 5 "Name\|Containers"
echo ""

echo "🔍 5. Verificando se a imagem existe..."
docker images | grep lidfe-3d-api
echo ""

echo "🔍 6. Tentando pull da imagem..."
docker pull paxley/lidfe-3d-api:latest
echo ""

echo "🔍 7. Inspecionando serviço..."
docker service inspect lidfe-3d-api_api --pretty
echo ""

echo "╔══════════════════════════════════════════════════════════╗"
echo "║   Diagnóstico Completo                                   ║"
echo "╚══════════════════════════════════════════════════════════╝"


