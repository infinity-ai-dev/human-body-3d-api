#!/bin/bash

# Script de Deploy - LIDFE 3D API
# Deploy no Docker Swarm com Traefik

set -e

echo "╔═══════════════════════════════════════════════════════════════╗"
echo "║   LIDFE 3D API - Deploy para api.corpohumano3d.mayacrm.shop ║"
echo "╚═══════════════════════════════════════════════════════════════╝"
echo ""

# Verificar se está no diretório correto
if [ ! -f "pom.xml" ]; then
    echo "❌ Erro: Execute este script no diretório human-body-3d-api/"
    exit 1
fi

# Verificar se .env existe
if [ ! -f ".env" ]; then
    echo "⚠️  Arquivo .env não encontrado!"
    echo "📝 Copie .env.example para .env e configure suas credenciais:"
    echo "   cp .env.example .env"
    echo "   nano .env"
    exit 1
fi

# Carregar variáveis de ambiente
source .env

# Verificar variáveis obrigatórias
if [ -z "$SUPABASE_DB_PASSWORD" ]; then
    echo "❌ Erro: SUPABASE_DB_PASSWORD não configurado no .env"
    exit 1
fi

if [ -z "$SUPABASE_ANON_KEY" ]; then
    echo "❌ Erro: SUPABASE_ANON_KEY não configurado no .env"
    exit 1
fi

echo "✅ Variáveis de ambiente carregadas"
echo ""

# Build da aplicação
echo "🔨 Compilando aplicação..."
mvn clean package -DskipTests

if [ $? -ne 0 ]; then
    echo "❌ Erro ao compilar aplicação"
    exit 1
fi

echo "✅ Compilação concluída"
echo ""

# Build da imagem Docker
echo "🐳 Construindo imagem Docker..."
docker build -t lidfe-3d-api:latest .

if [ $? -ne 0 ]; then
    echo "❌ Erro ao construir imagem Docker"
    exit 1
fi

echo "✅ Imagem Docker construída"
echo ""

# Verificar se Docker Swarm está ativo
if ! docker info | grep -q "Swarm: active"; then
    echo "⚠️  Docker Swarm não está ativo. Inicializando..."
    docker swarm init
    echo "✅ Docker Swarm inicializado"
fi

# Verificar se network_public existe
if ! docker network ls | grep -q "network_public"; then
    echo "📡 Criando rede network_public..."
    docker network create --driver=overlay --attachable network_public
    echo "✅ Rede criada"
fi

# Deploy no Swarm
echo ""
echo "🚀 Fazendo deploy no Docker Swarm..."
docker stack deploy -c docker-compose.yml lidfe-3d-api

if [ $? -ne 0 ]; then
    echo "❌ Erro ao fazer deploy"
    exit 1
fi

echo ""
echo "✅ Deploy realizado com sucesso!"
echo ""
echo "🔍 Verificando status do serviço..."
sleep 5
docker service ls | grep lidfe-3d-api

echo ""
echo "📊 Logs do serviço (últimas 50 linhas):"
docker service logs --tail 50 lidfe-3d-api_api

echo ""
echo "╔═══════════════════════════════════════════════════════════════╗"
echo "║                    Deploy Concluído!                          ║"
echo "╠═══════════════════════════════════════════════════════════════╣"
echo "║                                                               ║"
echo "║  🌐 URL: https://api.corpohumano3d.mayacrm.shop              ║"
echo "║  📚 Docs: https://api.corpohumano3d.mayacrm.shop/api/v1/...  ║"
echo "║           .../swagger-ui.html                                 ║"
echo "║  💚 Health: https://api.corpohumano3d.mayacrm.shop/api/v1... ║"
echo "║             .../health                                        ║"
echo "║                                                               ║"
echo "╚═══════════════════════════════════════════════════════════════╝"
echo ""
echo "📝 Comandos úteis:"
echo "   Ver logs:      docker service logs -f lidfe-3d-api_api"
echo "   Ver status:    docker service ps lidfe-3d-api_api"
echo "   Escalar:       docker service scale lidfe-3d-api_api=3"
echo "   Atualizar:     docker service update lidfe-3d-api_api --image lidfe-3d-api:latest"
echo "   Remover:       docker stack rm lidfe-3d-api"
echo ""


