#!/bin/bash

# Script de teste da API 3D
# Testa todos os endpoints principais

API_URL="https://api.corpohumano3d.mayacrm.shop/api/v1"

echo "🧪 Testando API 3D - Corpo Humano"
echo "=================================="
echo ""

# Teste 1: Health Check
echo "1️⃣  Testando Health Check..."
response=$(curl -s -w "\n%{http_code}" "${API_URL}/health")
http_code=$(echo "$response" | tail -n1)
body=$(echo "$response" | sed '$d')

if [ "$http_code" == "200" ]; then
    echo "✅ Health Check OK (HTTP $http_code)"
    echo "   Resposta: $body"
else
    echo "❌ Health Check FALHOU (HTTP $http_code)"
    echo "   Resposta: $body"
fi
echo ""

# Teste 2: Listar Modelos
echo "2️⃣  Testando Listar Modelos..."
response=$(curl -s -w "\n%{http_code}" "${API_URL}/models")
http_code=$(echo "$response" | tail -n1)
body=$(echo "$response" | sed '$d')

if [ "$http_code" == "200" ]; then
    echo "✅ Listar Modelos OK (HTTP $http_code)"
    count=$(echo "$body" | grep -o '"id"' | wc -l | tr -d ' ')
    echo "   Modelos encontrados: $count"
    if [ "$count" -gt "0" ]; then
        echo "   Primeiro modelo: $(echo "$body" | head -c 200)..."
    fi
else
    echo "❌ Listar Modelos FALHOU (HTTP $http_code)"
    echo "   Resposta: $body"
fi
echo ""

# Teste 3: Swagger UI (documentação)
echo "3️⃣  Testando Swagger UI..."
response=$(curl -s -w "\n%{http_code}" "${API_URL}/swagger-ui.html" -o /dev/null)
http_code=$(echo "$response" | tail -n1)

if [ "$http_code" == "200" ] || [ "$http_code" == "302" ]; then
    echo "✅ Swagger UI acessível (HTTP $http_code)"
    echo "   URL: ${API_URL}/swagger-ui.html"
else
    echo "❌ Swagger UI não acessível (HTTP $http_code)"
fi
echo ""

# Teste 4: API Docs (OpenAPI)
echo "4️⃣  Testando API Docs (OpenAPI)..."
response=$(curl -s -w "\n%{http_code}" "${API_URL}/api-docs" -o /dev/null)
http_code=$(echo "$response" | tail -n1)

if [ "$http_code" == "200" ]; then
    echo "✅ API Docs acessível (HTTP $http_code)"
    echo "   URL: ${API_URL}/api-docs"
else
    echo "❌ API Docs não acessível (HTTP $http_code)"
fi
echo ""

echo "=================================="
echo "✅ Testes concluídos!"
echo ""
echo "📚 Documentação: ${API_URL}/swagger-ui.html"
echo "🌐 API Base: ${API_URL}"


