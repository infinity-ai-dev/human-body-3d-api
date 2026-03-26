#!/bin/bash

# Script de Atualização - LIDFE 3D API
# Atualiza o serviço sem downtime

set -e

echo "🔄 Atualizando LIDFE 3D API..."
echo ""

# Compilar
echo "🔨 Compilando aplicação..."
mvn clean package -DskipTests

# Build nova imagem
echo "🐳 Construindo nova imagem..."
docker build -t lidfe-3d-api:latest .

# Atualizar serviço (rolling update)
echo "🚀 Atualizando serviço..."
docker service update \
  --image lidfe-3d-api:latest \
  --update-parallelism 1 \
  --update-delay 10s \
  lidfe-3d-api_api

echo ""
echo "✅ Atualização iniciada!"
echo ""
echo "🔍 Acompanhe o progresso:"
echo "   docker service ps lidfe-3d-api_api"
echo ""
echo "📊 Ver logs:"
echo "   docker service logs -f lidfe-3d-api_api"


