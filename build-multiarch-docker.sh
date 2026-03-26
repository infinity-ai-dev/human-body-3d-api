#!/bin/bash

# Script de Build Multi-Arquitetura (sem Maven local)
# Compilação acontece dentro do Docker

set -e

echo "╔══════════════════════════════════════════════════════════╗"
echo "║   LIDFE 3D API - Build Multi-Arquitetura (Docker)      ║"
echo "╚══════════════════════════════════════════════════════════╝"
echo ""

# Configurações
DOCKER_USERNAME="${DOCKER_USERNAME:-paxley}"
IMAGE_NAME="${DOCKER_USERNAME}/lidfe-3d-api"
VERSION="${VERSION:-latest}"
PLATFORMS="linux/amd64,linux/arm64"

echo "📦 Configurações:"
echo "   Imagem: $IMAGE_NAME:$VERSION"
echo "   Plataformas: $PLATFORMS"
echo "   Build: Multi-stage (compila no Docker)"
echo ""

# Verificar se Docker está rodando
if ! docker info > /dev/null 2>&1; then
    echo "❌ Erro: Docker não está rodando!"
    echo "   Inicie o Docker Desktop e tente novamente."
    exit 1
fi

# Verificar se buildx está disponível
if ! docker buildx version > /dev/null 2>&1; then
    echo "❌ Erro: docker buildx não está disponível!"
    echo "   Atualize o Docker para a versão mais recente."
    exit 1
fi

# Criar builder multi-plataforma se não existir
echo "🔧 Configurando builder multi-plataforma..."
if ! docker buildx ls | grep -q "lidfe-multiarch"; then
    docker buildx create --name lidfe-multiarch --driver docker-container --use
    echo "✅ Builder criado"
else
    docker buildx use lidfe-multiarch
    echo "✅ Usando builder existente"
fi

# Inicializar builder
echo "🚀 Inicializando builder..."
docker buildx inspect --bootstrap

echo ""
echo "🐳 Construindo imagem multi-arquitetura..."
echo "   Maven irá compilar dentro do Docker"
echo "   Isso pode levar 10-15 minutos..."
echo ""

docker buildx build \
    --platform $PLATFORMS \
    --tag $IMAGE_NAME:$VERSION \
    --tag $IMAGE_NAME:v1.0.0 \
    --push \
    .

if [ $? -ne 0 ]; then
    echo "❌ Erro ao fazer build/push da imagem"
    exit 1
fi

echo ""
echo "╔══════════════════════════════════════════════════════════╗"
echo "║              Build Multi-Arch Concluído!                ║"
echo "╠══════════════════════════════════════════════════════════╣"
echo "║                                                          ║"
echo "║  ✅ Imagem: $IMAGE_NAME:$VERSION"
echo "║  📦 Plataformas:                                         ║"
echo "║     - linux/amd64 (VPS)                                  ║"
echo "║     - linux/arm64 (Mac M1/M2)                            ║"
echo "║  🔨 Compilação: Multi-stage build                        ║"
echo "║                                                          ║"
echo "╚══════════════════════════════════════════════════════════╝"
echo ""
echo "🚀 Próximos passos:"
echo "   1. No servidor VPS, use:"
echo "      docker pull $IMAGE_NAME:$VERSION"
echo ""
echo "   2. Ou atualize docker-compose.yml:"
echo "      image: $IMAGE_NAME:$VERSION"
echo ""
echo "   3. Deploy:"
echo "      docker stack deploy -c docker-compose.yml lidfe-3d-api"
echo ""

