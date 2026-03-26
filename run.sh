#!/bin/bash

# Script para executar a API LIDFE Human Body 3D

echo "╔══════════════════════════════════════════════════════════╗"
echo "║   LIDFE Human Body 3D API - Iniciando...                ║"
echo "╚══════════════════════════════════════════════════════════╝"
echo ""

# Verificar se o Java está instalado
if ! command -v java &> /dev/null; then
    echo "❌ Java não encontrado. Instale Java 17+ primeiro."
    exit 1
fi

# Verificar versão do Java
JAVA_VERSION=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}' | cut -d'.' -f1)
if [ "$JAVA_VERSION" -lt 17 ]; then
    echo "❌ Java 17+ é necessário. Versão atual: $JAVA_VERSION"
    exit 1
fi

echo "✅ Java $JAVA_VERSION encontrado"

# Verificar se o Maven está instalado
if ! command -v mvn &> /dev/null; then
    echo "❌ Maven não encontrado. Instale Maven 3.6+ primeiro."
    exit 1
fi

echo "✅ Maven encontrado"

# Criar diretórios de storage
echo "📁 Criando diretórios de storage..."
mkdir -p ~/lidfe-3d-models/temp
mkdir -p ~/lidfe-3d-models/thumbnails

# Compilar projeto
echo ""
echo "🔨 Compilando projeto..."
mvn clean package -DskipTests

if [ $? -ne 0 ]; then
    echo "❌ Erro ao compilar projeto"
    exit 1
fi

echo "✅ Compilação concluída"

# Executar aplicação
echo ""
echo "🚀 Iniciando aplicação..."
echo ""

java -jar target/human-body-3d-api-1.0.0.jar


