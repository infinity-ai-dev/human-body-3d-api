#!/bin/bash

# Build Local (apenas para arquitetura atual)
# Útil para testes rápidos

set -e

echo "🔨 Build Local - LIDFE 3D API"
echo ""

# Compilar aplicação
echo "📦 Compilando aplicação..."
mvn clean package -DskipTests

if [ $? -ne 0 ]; then
    echo "❌ Erro ao compilar"
    exit 1
fi

echo "✅ Compilação concluída"
echo ""

# Build da imagem Docker (apenas arquitetura atual)
echo "🐳 Construindo imagem Docker..."
docker build -t lidfe-3d-api:latest .

if [ $? -ne 0 ]; then
    echo "❌ Erro ao construir imagem"
    exit 1
fi

echo ""
echo "✅ Build concluído!"
echo ""
echo "🚀 Para testar localmente:"
echo "   docker-compose up"
echo ""


