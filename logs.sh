#!/bin/bash

# Ver logs da API em tempo real

echo "📊 Logs LIDFE 3D API (Ctrl+C para sair)"
echo ""

docker service logs -f --tail 100 lidfe-3d-api_api


