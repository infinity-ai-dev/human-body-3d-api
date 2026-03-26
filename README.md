# 🏥 LIDFE Human Body 3D API

API REST para processamento e gerenciamento de modelos 3D do corpo humano, integrada ao projeto LIDFE.

## ✅ Status: 100% Funcional e Rodando em Produção

- ✅ Integração real com Supabase Storage
- ✅ Bucket público `3d-models` criado
- ✅ Tabela `models_3d` no banco de dados  
- ✅ Upload e download funcionando
- ✅ CORS configurado
- ✅ Docker Swarm + Traefik configurado
- ✅ 9 endpoints REST operacionais
- ✅ **Deploy em produção concluído** (31/12/2025)
- ✅ **Conexão com Supabase PostgreSQL estabelecida com sucesso**

## 🌐 URLs

- **Produção**: https://api.corpohumano3d.mayacrm.shop
- **Local**: http://localhost:8080/api/v1
- **Swagger**: /swagger-ui.html
- **Health**: /health

---

## 📋 Índice

- [Quick Start](#-quick-start)
- [Deploy em Produção](#-deploy-em-produção)
- [Endpoints da API](#-endpoints-da-api)
- [Integração Flutter](#-integração-flutter)
- [Configuração](#-configuração)
- [Tipos e Condições](#-tipos-e-condições-médicas)
- [Troubleshooting](#-troubleshooting)
- [Changelog](#-changelog)

---

## ⚡ Quick Start

### Desenvolvimento Local

```bash
# 1. Instalar dependências (macOS)
brew install openjdk@17 maven

# 2. Executar
cd human-body-3d-api
./run.sh

# 3. Testar
curl http://localhost:8080/api/v1/health
open http://localhost:8080/api/v1/swagger-ui.html
```

### Build Multi-Arquitetura (Mac + VPS)

```bash
# Build para ARM64 (Mac) e AMD64 (VPS)
# Usa multi-stage build (Maven compila no Docker)
./build-multiarch-docker.sh

# Ou se tiver Maven instalado localmente (mais rápido)
./build-multiarch.sh

# Ou build local apenas (mais rápido para testes)
./build-local.sh
```

**Nota**: O build multi-arch leva ~10-15 minutos na primeira vez (baixa dependências Maven).

### Deploy em Produção (Docker Swarm)

```bash
# 1. Configurar
cp .env.example .env
nano .env  # Adicionar senhas reais

# 2. Deploy
./deploy.sh

# 3. Verificar
curl https://api.corpohumano3d.mayacrm.shop/api/v1/health
```

---

## 🚀 Deploy em Produção

### Pré-requisitos

#### No Mac (Build)
- Docker Desktop rodando
- Maven instalado: `brew install maven`
- Conta no Docker Hub (ou outro registry)

#### No Servidor VPS
- Docker instalado
- Docker Swarm inicializado: `docker swarm init`
- Traefik rodando: `docker service ls | grep traefik`
- Rede pública: `docker network create --driver=overlay --attachable network_public`

### Passo a Passo

#### 1. Build e Push da Imagem (no Mac)

```bash
# Login no Docker Hub
docker login

# Build multi-arquitetura e push
./build-multiarch.sh
```

Isso vai:
- ✅ Compilar aplicação Java
- ✅ Criar imagem para **linux/amd64** (VPS)
- ✅ Criar imagem para **linux/arm64** (Mac M1/M2)
- ✅ Fazer push para `mayacrm/lidfe-3d-api:latest`

#### 2. Copiar Configuração para Servidor

```bash
# Do seu computador local
scp docker-compose.yml .env usuario@servidor:/opt/human-body-3d-api/
```

#### 3. Configurar e Deploy (no Servidor)

```bash
# No servidor
ssh usuario@servidor
cd /opt/human-body-3d-api

# Criar .env (se não enviou via scp)
cp .env.example .env
nano .env  # Configurar senhas

# Pull da imagem
docker pull mayacrm/lidfe-3d-api:latest

# Deploy
docker stack deploy -c docker-compose.yml lidfe-3d-api
```

#### 4. Executar Deploy com Script (Alternativa)

```bash
# Se quiser compilar no servidor (não recomendado)
./deploy.sh
```

**Nota**: É melhor usar a imagem pré-construída do Docker Hub para evitar compilar no servidor.

#### 5. Verificar Deploy

```bash
# Health check
curl https://api.corpohumano3d.mayacrm.shop/api/v1/health

# Ver logs
./logs.sh

# Status do serviço
docker service ps lidfe-3d-api_api
```

### Configuração do Traefik

O `docker-compose.yml` já está configurado com:

- ✅ **SSL automático** (Let's Encrypt)
- ✅ **HTTP → HTTPS** redirect
- ✅ **CORS** headers
- ✅ **Health check**
- ✅ **Subdomínio**: api.corpohumano3d.mayacrm.shop

### Atualizar em Produção (Zero Downtime)

#### Opção 1: Atualizar Imagem (Recomendado)

```bash
# No Mac: build e push nova versão
./build-multiarch.sh

# No servidor: pull e update
docker pull mayacrm/lidfe-3d-api:latest
docker service update --image mayacrm/lidfe-3d-api:latest lidfe-3d-api_api
```

#### Opção 2: Com Script

```bash
# No servidor
cd /opt/human-body-3d-api
./update.sh
```

### Comandos Úteis

```bash
# Ver logs em tempo real
./logs.sh

# Status do serviço
docker service ps lidfe-3d-api_api

# Escalar para 3 réplicas
docker service scale lidfe-3d-api_api=3

# Rollback
docker service rollback lidfe-3d-api_api

# Remover
docker stack rm lidfe-3d-api
```

---

## 📊 Endpoints da API

### Base URL

- **Produção**: `https://api.corpohumano3d.mayacrm.shop/api/v1`
- **Local**: `http://localhost:8080/api/v1`

### Modelos 3D

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| POST | `/models/upload` | Upload de modelo 3D |
| GET | `/models` | Listar todos os modelos |
| GET | `/models/{id}` | Buscar por ID |
| GET | `/models/user/{userId}` | Modelos do usuário |
| GET | `/models/type/{type}` | Buscar por tipo |
| GET | `/models/condition/{condition}` | Buscar por condição médica |
| PUT | `/models/{id}/condition` | Atualizar condição |
| DELETE | `/models/{id}` | Deletar modelo |
| GET | `/models/recommend` | Recomendar modelos |

### Sistema

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/health` | Status da API |
| GET | `/swagger-ui.html` | Documentação interativa |
| GET | `/api-docs` | Especificação OpenAPI |

### Exemplos

#### Upload de Modelo

```bash
curl -X POST https://api.corpohumano3d.mayacrm.shop/api/v1/models/upload \
  -F "file=@modelo.gltf" \
  -F "name=Fígado Saudável" \
  -F "type=LIVER" \
  -F "medicalCondition=HEALTHY" \
  -F "userId=user123"
```

#### Listar Modelos por Condição

```bash
curl https://api.corpohumano3d.mayacrm.shop/api/v1/models/condition/FATTY_LIVER
```

---

## 📱 Integração Flutter

### 1. Configuração da API

Foi criado um arquivo de configuração centralizado em `lib/backend/api_3d/api_3d_config.dart` que gerencia a URL da API automaticamente.

**Importante sobre Docker e Web:**
- ⚠️ **Web (navegador)**: Sempre usa URL pública (`https://api.corpohumano3d.mayacrm.shop`)
  - Requisições do navegador partem do cliente (navegador do usuário), não do container Docker
  - Não é possível usar comunicação interna Docker (`lidfe-3d-api:8080`) do lado do cliente
  - O código JavaScript do Flutter Web roda no navegador, não no container
  - **Solução**: Usar URL pública via Traefik (já configurado com SSL)
- ✅ **Mobile/Desktop**: Usa URL pública com SSL
- 🔧 **Desenvolvimento**: Pode usar `localhost` (comentado por padrão)

**Nota sobre Otimização Docker:**
Se no futuro você quiser otimizar a comunicação entre containers, você poderia:
1. Criar um proxy reverso no Nginx do web que redireciona `/api/3d/*` para `http://lidfe-3d-api:8080`
2. Fazer requisições do Flutter para `/api/3d/...` ao invés da URL completa
3. Isso reduziria latência, mas adicionaria complexidade de configuração

**Atualmente, a solução recomendada é usar a URL pública via Traefik**, que já está funcionando perfeitamente e é mais simples de manter.

### 2. Usar a Configuração

```dart
import 'package:http/http.dart' as http;
import 'dart:convert';
import '/backend/api_3d/api_3d_config.dart';

// Obter URL base
final baseUrl = Api3DConfig.getBaseUrl();
// Retorna: https://api.corpohumano3d.mayacrm.shop/api/v1

// Obter URL completa de um endpoint
final healthUrl = Api3DConfig.getEndpointUrl('/health');
// Retorna: https://api.corpohumano3d.mayacrm.shop/api/v1/health

// Headers padrão
final headers = Api3DConfig.getDefaultHeaders();
```

### 3. Exemplo de Serviço

```dart
import 'package:http/http.dart' as http;
import 'dart:convert';
import 'dart:io';
import '/backend/api_3d/api_3d_config.dart';

class Model3DService {
  // URL base obtida automaticamente da configuração
  String get baseUrl => Api3DConfig.getBaseUrl();
  
  Future<List<dynamic>> listModels(String userId) async {
    final url = Api3DConfig.getEndpointUrl('/models/user/$userId');
    final headers = Api3DConfig.getDefaultHeaders();
    
    final response = await http.get(
      Uri.parse(url),
      headers: headers,
    );
    
    if (response.statusCode == 200) {
      return json.decode(response.body);
    }
    throw Exception('Erro ao listar modelos: ${response.statusCode}');
  }
  
  Future<Map<String, dynamic>> uploadModel({
    required File file,
    required String name,
    required String type,
    String? medicalCondition,
    int? severity,
    String? userId,
  }) async {
    final url = Api3DConfig.getEndpointUrl('/models/upload');
    var request = http.MultipartRequest('POST', Uri.parse(url));
    
    // Adicionar headers
    request.headers.addAll(Api3DConfig.getDefaultHeaders());
    
    // Adicionar arquivo
    request.files.add(await http.MultipartFile.fromPath('file', file.path));
    
    // Adicionar campos
    request.fields['name'] = name;
    request.fields['type'] = type;
    if (medicalCondition != null) request.fields['medicalCondition'] = medicalCondition;
    if (severity != null) request.fields['severity'] = severity.toString();
    if (userId != null) request.fields['userId'] = userId;
    
    var response = await request.send();
    var responseData = await response.stream.bytesToString();
    
    if (response.statusCode == 201) {
      return json.decode(responseData);
    }
    throw Exception('Erro ao fazer upload: ${response.statusCode}');
  }
  
  Future<List<dynamic>> getModelsByCondition(String condition) async {
    final url = Api3DConfig.getEndpointUrl('/models/condition/$condition');
    final headers = Api3DConfig.getDefaultHeaders();
    
    final response = await http.get(
      Uri.parse(url),
      headers: headers,
    );
    
    if (response.statusCode == 200) {
      return json.decode(response.body);
    }
    throw Exception('Erro ao buscar modelos: ${response.statusCode}');
  }
}
```

### 5. Estrutura de Arquivos Criados

```
lib/backend/api_3d/
├── api_3d_config.dart      # Configuração de URL e headers
├── model_3d_struct.dart    # Modelo de dados (Model3DStruct + Enums)
├── model_3d_service.dart   # Serviço completo (Model3DService)
└── api_3d.dart            # Exportação centralizada
```

### 6. Enums Disponíveis

#### Model3DType (Tipos de Modelos)
- `fullBody` - Corpo Completo
- `liver` - Fígado
- `heart` - Coração
- `brain` - Cérebro
- `lungs` - Pulmões
- `kidney` - Rins
- `stomach` - Estômago
- `intestine` - Intestino
- `vascularSystem` - Sistema Vascular
- `skeletal` - Esqueleto
- `muscular` - Sistema Muscular
- `other` - Outro

#### Model3DFormat (Formatos de Arquivo)
- `gltf` - GLTF (JSON)
- `glb` - GLB (Binário)
- `obj` - OBJ
- `fbx` - FBX

#### Model3DMedicalCondition (Condições Médicas)
- `healthy` - Saudável
- `fattyLiver` - Gordura no Fígado
- `liverCirrhosis` - Cirrose Hepática
- `inflamedVein` - Veia Inflamada
- `varicoseVeins` - Varizes
- `aneurysm` - Aneurisma
- `coronaryBlockage` - Obstrução Coronária
- `pulmonaryEdema` - Edema Pulmonar
- `kidneyStone` - Pedra no Rim
- `gastricUlcer` - Úlcera Gástrica
- `boneFracture` - Fratura Óssea
- `arthritis` - Artrite
- `muscleTear` - Lesão Muscular
- `other` - Outra Condição

### 7. Métodos Disponíveis no Model3DService

- `uploadModel()` - Upload de modelo 3D
- `listAllModels()` - Listar todos os modelos
- `getModelById(id)` - Buscar por ID
- `getModelsByUser(userId)` - Modelos do usuário
- `getModelsByType(type)` - Buscar por tipo
- `getModelsByCondition(condition)` - Buscar por condição
- `updateCondition(id, condition, severity?)` - Atualizar condição
- `deleteModel(id)` - Deletar modelo
- `recommendModels(type?, condition?, limit?)` - Recomendações
- `healthCheck()` - Status da API

### 3. Visualizar Modelo 3D

Para visualizar modelos 3D, você precisa adicionar a dependência `model_viewer_plus` ao `pubspec.yaml`:

```yaml
dependencies:
  model_viewer_plus: ^1.7.0
```

```dart
import 'package:model_viewer_plus/model_viewer_plus.dart';

ModelViewer(
  src: model.fileUrl, // URL do arquivo GLTF/GLB
  alt: model.name,
  autoRotate: true,
  cameraControls: true,
  ar: true,  // Realidade aumentada
  backgroundColor: Color(0xFFEEEEEE),
)
```

### 4. Exemplo Completo - Diagnóstico com Visualização 3D

#### 4.1. Upload de Modelo com Diagnóstico

```dart
import '/backend/api_3d/api_3d.dart';
import '/flutter_flow/upload_data.dart';
import '/auth/supabase_auth/auth_util.dart';

Future<void> uploadDiagnosisModel({
  required SelectedFile file,
  required String patientName,
  required Model3DMedicalCondition condition,
  int severity = 50,
}) async {
  final service = Model3DService();
  
  try {
    final model = await service.uploadModel(
      file: file,
      name: 'Diagnóstico: ${patientName}',
      type: Model3DType.liver,
      description: 'Modelo gerado a partir de diagnóstico médico',
      medicalCondition: condition,
      severity: severity,
      userId: currentUserUid, // ID do usuário atual
    );
    
    print('✅ Modelo enviado com sucesso! ID: ${model.id}');
    print('📁 URL: ${model.fileUrl}');
  } on Model3DServiceException catch (e) {
    print('❌ Erro: ${e.message}');
  }
}
```

#### 4.2. Buscar Modelos por Condição Médica

```dart
Future<List<Model3DStruct>> getModelsForCondition(
  Model3DMedicalCondition condition,
) async {
  final service = Model3DService();
  
  try {
    final models = await service.getModelsByCondition(condition);
    return models;
  } on Model3DServiceException catch (e) {
    print('❌ Erro: ${e.message}');
    return [];
  }
}

// Uso:
final fattyLiverModels = await getModelsForCondition(
  Model3DMedicalCondition.fattyLiver,
);
```

#### 4.3. Exemplo Completo - Diagnóstico com Visualização 3D

```dart
import '/backend/api_3d/api_3d.dart';
import 'package:model_viewer_plus/model_viewer_plus.dart';

Future<void> showDiagnosisWithModel(
  Model3DMedicalCondition condition,
  int severity,
) async {
  final service = Model3DService();
  
  try {
    // Buscar modelos para a condição
    final models = await service.getModelsByCondition(condition);
    
    if (models.isEmpty) {
      print('⚠️ Nenhum modelo encontrado para esta condição');
      return;
    }
    
    // Filtrar por severidade similar
    final recommendedModels = models.where((m) {
      final severityDiff = (m.severity - severity).abs();
      return severityDiff <= 20; // Diferença máxima de 20
    }).toList();
    
    // Usar o modelo mais próximo ou o primeiro disponível
    final model = recommendedModels.isNotEmpty 
        ? recommendedModels.first 
        : models.first;
    
    // Navegar para tela de visualização
    Navigator.push(
      context,
      MaterialPageRoute(
        builder: (context) => Scaffold(
          appBar: AppBar(title: Text('Diagnóstico: ${condition.description}')),
          body: Column(
            children: [
              Expanded(
                child: ModelViewer(
                  src: model.fileUrl,
                  alt: model.name,
                  autoRotate: true,
                  cameraControls: true,
                  ar: true,
                ),
              ),
              Padding(
                padding: EdgeInsets.all(16),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text('Condição: ${condition.description}'),
                    Text('Severidade: ${model.severity}/100'),
                    Text('Tipo: ${model.type}'),
                  ],
                ),
              ),
            ],
          ),
        ),
      ),
    );
  } on Model3DServiceException catch (e) {
    print('❌ Erro: ${e.message}');
    // Mostrar erro ao usuário
  }
}

// Uso:
await showDiagnosisWithModel(
  Model3DMedicalCondition.fattyLiver,
  75,
);
```
  
  if (models.isNotEmpty) {
    final model = models.first;
    
    Navigator.push(
      context,
      MaterialPageRoute(
        builder: (context) => Scaffold(
          appBar: AppBar(title: Text('Seu Diagnóstico')),
          body: Column(
            children: [
              ModelViewer(
                src: model['fileUrl'],
                autoRotate: true,
                cameraControls: true,
              ),
              Padding(
                padding: EdgeInsets.all(16),
                child: Column(
                  children: [
                    Text('Gordura no Fígado', 
                      style: TextStyle(fontSize: 24, fontWeight: FontWeight.bold)),
                    SizedBox(height: 16),
                    Text('Severidade: $severity%'),
                    LinearProgressIndicator(value: severity / 100),
                  ],
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}
```

---

## 🔧 Configuração

### Variáveis de Ambiente

O projeto usa variáveis de ambiente para configuração. Edite `src/main/resources/application.yml` ou use variáveis do sistema:

```yaml
# Banco de Dados
SPRING_DATASOURCE_URL=jdbc:postgresql://db.xradpyucukbqaulzhdab.supabase.co:5432/postgres
SPRING_DATASOURCE_PASSWORD=sua_senha

# Supabase Storage
APP_SUPABASE_URL=https://xradpyucukbqaulzhdab.supabase.co
APP_SUPABASE_ANON_KEY=sua_anon_key
APP_SUPABASE_STORAGE_BUCKET=3d-models

# CORS
APP_CORS_ALLOWED_ORIGINS=http://localhost:*,https://lidfe.mayacrm.shop
```

### Arquivo .env (Produção)

```env
# .env
SUPABASE_DB_PASSWORD=sua_senha_postgres
SUPABASE_ANON_KEY=eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

### Limites e Configurações

- **Tamanho máximo arquivo**: 50MB
- **Vértices máximos**: 1.000.000
- **Polígonos máximos**: 500.000
- **Thumbnail**: 512x512px
- **Formatos suportados**: GLTF, GLB, OBJ, FBX

---

## 🎨 Tipos e Condições Médicas

### Tipos de Modelos (11)

- `FULL_BODY` - Corpo completo
- `LIVER` - Fígado
- `HEART` - Coração
- `BRAIN` - Cérebro
- `LUNGS` - Pulmões
- `KIDNEY` - Rins
- `STOMACH` - Estômago
- `INTESTINE` - Intestino
- `VASCULAR_SYSTEM` - Sistema vascular
- `SKELETAL` - Esqueleto
- `MUSCULAR` - Sistema muscular
- `OTHER` - Outro

### Condições Médicas (14)

- `HEALTHY` - Saudável
- `FATTY_LIVER` - Gordura no fígado
- `LIVER_CIRRHOSIS` - Cirrose hepática
- `INFLAMED_VEIN` - Veia inflamada
- `VARICOSE_VEINS` - Varizes
- `ANEURYSM` - Aneurisma
- `CORONARY_BLOCKAGE` - Obstrução coronária
- `PULMONARY_EDEMA` - Edema pulmonar
- `KIDNEY_STONE` - Pedra no rim
- `GASTRIC_ULCER` - Úlcera gástrica
- `BONE_FRACTURE` - Fratura óssea
- `ARTHRITIS` - Artrite
- `MUSCLE_TEAR` - Lesão muscular
- `OTHER` - Outra condição

---

## 🗄️ Banco de Dados

### Supabase - Configurado via MCP

#### Bucket Storage
```
Nome: 3d-models
Tipo: Público
Limite: 50MB
Formatos: GLTF, GLB, OBJ, FBX
```

#### Tabela: models_3d

```sql
CREATE TABLE models_3d (
  id BIGSERIAL PRIMARY KEY,
  name VARCHAR(255) NOT NULL,
  description TEXT,
  type VARCHAR(50) NOT NULL,
  format VARCHAR(10) NOT NULL,
  file_url VARCHAR(500) NOT NULL,
  thumbnail_url VARCHAR(500),
  vertex_count INTEGER,
  polygon_count INTEGER,
  file_size BIGINT,
  medical_condition VARCHAR(50),
  severity INTEGER CHECK (severity >= 0 AND severity <= 100),
  user_id VARCHAR(100),
  active BOOLEAN DEFAULT TRUE NOT NULL,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW() NOT NULL,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW() NOT NULL
);
```

**Recursos:**
- ✅ 5 índices para performance
- ✅ RLS (Row Level Security) habilitado
- ✅ 4 políticas de segurança (usuários só veem seus modelos)
- ✅ Trigger para updated_at automático

---

## 🐛 Troubleshooting

### API não inicia

```bash
# Ver logs
./logs.sh

# Verificar variáveis de ambiente
docker service inspect lidfe-3d-api_api | grep -A 10 Env
```

### Erro 502 Bad Gateway

A API pode levar ~60s para inicializar completamente. Aguarde e verifique os logs.

```bash
docker service logs lidfe-3d-api_api
```

### Erro de certificado SSL

```bash
# Ver logs do Traefik
docker service logs traefik | grep acme

# Forçar renovação
docker service update --force traefik
```

### ✅ Configuração Correta do Supabase Pooler

**Connection String Configurada:**

Para aplicações persistentes (Spring Boot), use **Session Pooler** (porta 5432):

```
jdbc:postgresql://aws-1-us-east-1.pooler.supabase.com:5432/postgres?sslmode=require
```

**Credenciais:**
- **Host**: `aws-1-us-east-1.pooler.supabase.com`
- **Port**: `5432` (Session mode - recomendado para Spring Boot)
- **Database**: `postgres`
- **Username**: `postgres.xradpyucukbqaulzhdab`
- **Password**: `projetoLidfe`
- **SSL**: `sslmode=require`

**Diferença entre Transaction e Session Pooler:**
- **Transaction Pooler (porta 6543)**: Para serverless/edge functions - requer `pgbouncer=true`
- **Session Pooler (porta 5432)**: Para aplicações persistentes - não requer parâmetros extras

---

### 🔧 Configuração do n8n com Supabase

Para conectar o n8n ao Supabase PostgreSQL:

1. **Host**: `aws-1-us-east-1.pooler.supabase.com`
2. **Port**: `5432` (Session mode - **RECOMENDADO** para n8n) ou `6543` (Transaction mode)
3. **Database**: `postgres`
4. **User**: `postgres.xradpyucukbqaulzhdab` ⚠️ **OBRIGATÓRIO - não deixe vazio!**
5. **Password**: `projetoLidfe`
6. **SSL**: Habilitado (sslmode=require)

**Connection String Completa (se o n8n suportar):**
```
postgresql://postgres.xradpyucukbqaulzhdab:projetoLidfe@aws-1-us-east-1.pooler.supabase.com:5432/postgres?sslmode=require
```

### ⚠️ Erro: "Circuit breaker open: Unable to establish connection"

Este erro geralmente ocorre quando:
1. **Muitas tentativas falhadas anteriores** - Aguarde 2-5 minutos para o circuit breaker resetar
2. **Projeto Supabase pausado** - Verifique no dashboard se o projeto está ativo
3. **Pooler temporariamente indisponível** - Tente novamente após alguns minutos

**Soluções:**
- ✅ Aguarde 2-5 minutos e tente novamente
- ✅ Verifique se a **Port** está configurada corretamente (`5432` ou `6543`)
- ✅ Certifique-se de que o campo **User** não está vazio
- ✅ Verifique o status do projeto no dashboard do Supabase

### ⚠️ Erro: "Connection terminated unexpectedly" (n8n)

Este erro no n8n geralmente ocorre quando:
1. **Username com ponto não é interpretado corretamente** - O n8n pode ter problemas com `postgres.xradpyucukbqaulzhdab`
2. **SSL não configurado corretamente** - Certifique-se de que SSL está habilitado
3. **Timeout muito curto** - Aumente o timeout de conexão se disponível

**Soluções para n8n:**

**Opção 1: Usar Connection String Completa (se disponível)**
Se o n8n tiver opção de "Connection String" ao invés de campos separados, use:
```
postgresql://postgres.xradpyucukbqaulzhdab:projetoLidfe@aws-1-us-east-1.pooler.supabase.com:5432/postgres?sslmode=require
```

**Opção 2: Verificar Configuração SSL**
- Certifique-se de que **SSL** está habilitado/marcado
- Se houver opção de "SSL Mode", escolha `require` ou `prefer`

**Opção 3: Tentar Transaction Pooler (porta 6543)**
Se Session Pooler não funcionar, tente:
- **Port**: `6543`
- **Connection String**: `postgresql://postgres.xradpyucukbqaulzhdab:projetoLidfe@aws-1-us-east-1.pooler.supabase.com:6543/postgres?sslmode=require&pgbouncer=true`

**Opção 4: Verificar se o Username está sendo enviado corretamente**
- Certifique-se de que não há espaços antes/depois do username
- Tente copiar e colar o username diretamente: `postgres.xradpyucukbqaulzhdab`

---

### Erro ao conectar no Supabase (Outros problemas)

```bash
# Verificar variáveis
docker service inspect lidfe-3d-api_api | grep SUPABASE

# Testar conexão DNS
docker exec -it <container-id> ping db.xradpyucukbqaulzhdab.supabase.co
```

### Erro de CORS

Se tiver problemas de CORS, adicione sua origem em `application.yml`:

```yaml
app:
  cors:
    allowed-origins: http://localhost:*,https://seu-dominio.com
```

---

## 🛠️ Tecnologias

- ☕ **Java 17** - Linguagem
- 🌱 **Spring Boot 3.2.0** - Framework
- 🎮 **jMonkeyEngine 3.6.1** - Processamento 3D
- 🐘 **PostgreSQL** - Banco de dados (Supabase)
- ⚡ **Supabase Storage** - Armazenamento
- 📦 **Maven** - Build tool
- 🐳 **Docker + Swarm** - Containerização
- 🔀 **Traefik** - Load Balancer + SSL
- 📚 **Swagger/OpenAPI** - Documentação

---

## 🐳 Docker Multi-Arquitetura

### Imagens Suportadas

A aplicação está disponível como imagem Docker multi-arquitetura:

- **Registry**: `mayacrm/lidfe-3d-api:latest`
- **Plataformas**:
  - `linux/amd64` - Para servidores VPS (x86_64)
  - `linux/arm64` - Para Mac M1/M2 (ARM64)

### Build Local vs Registry

```bash
# Build local (rápido, apenas sua arquitetura)
./build-local.sh

# Build multi-arch e push (lento, mas funciona em ambas)
./build-multiarch.sh
```

### Usar Imagem do Registry

No `docker-compose.yml`:

```yaml
services:
  api:
    image: mayacrm/lidfe-3d-api:latest  # Usa imagem do registry
    # build: .  # Comente para não fazer build local
```

### Fazer Build Local

```yaml
services:
  api:
    build: .  # Build local
    # image: mayacrm/lidfe-3d-api:latest  # Comente
```

---

## 📝 Changelog

### v1.0.0 - 31/12/2025

#### ✅ Criado
- API REST completa com 9 endpoints
- Upload real para Supabase Storage
- Integração com banco Supabase
- Bucket `3d-models` público criado
- Tabela `models_3d` com RLS
- 5 índices para performance
- Docker Swarm + Traefik configurado
- SSL automático (Let's Encrypt)
- CORS configurado
- Health check implementado
- Scripts de deploy (deploy.sh, update.sh, logs.sh)

#### ✅ Corrigido
- SupabaseStorageService agora faz upload real (antes era simulado)
- CorsConfig usa `setAllowedOriginPatterns` (corrige erro com wildcards)
- Anon-key do Supabase atualizada

#### 🔧 Correções Aplicadas - 31/12/2025
- **Problema de Conectividade Resolvido**: Migrado de conexão direta (IPv6-only) para **Supabase Session Pooler (porta 5432)** que usa IPv4 nativo
- **Session Pooler**: Configurado com `sslmode=require` para conexão segura
- **Autenticação**: Username atualizado para formato Supavisor: `postgres.[PROJECT_REF]`
- **Performance**: Removidas flags DNS personalizadas, não mais necessárias com pooler IPv4
- RestTemplate agora usa injeção de dependência
- application.yml suporta variáveis de ambiente
- **application.yml corrigido**: Valores padrão atualizados para usar o endpoint correto do Supabase Pooler (`aws-1-us-east-1.pooler.supabase.com:5432`) e credenciais corretas
- **pom.xml recriado**: Adicionada dependência `commons-io` que estava faltando, causando erro de compilação
- **Build v1.0.3**: Nova imagem Docker publicada com todas as correções aplicadas
- **Deploy em Produção bem-sucedido**: Container funcionando corretamente com conexão ao Supabase estabelecida (31/12/2025 12:42 UTC)
- **Mensagem de inicialização corrigida**: URL de produção (`https://api.corpohumano3d.mayacrm.shop`) agora é exibida corretamente quando o perfil `prod` está ativo (v1.0.4)
- **Integração Flutter completa**: Criados `Model3DStruct`, `Model3DService`, `Api3DConfig` e documentação completa com exemplos de uso (01/01/2026)

#### 📦 Tecnologias
- Java 17 + Spring Boot 3.2.0
- jMonkeyEngine 3.6.1
- PostgreSQL (Supabase)
- Docker Multi-Arch (amd64 + arm64)
- Docker Swarm + Traefik
- Maven

#### 🐳 Docker
- Imagem multi-arquitetura criada
- Build para ARM64 (Mac M1/M2) e AMD64 (VPS)
- Registry: mayacrm/lidfe-3d-api:latest
- Scripts: build-multiarch-docker.sh (recomendado), build-multiarch.sh, build-local.sh
- Dockerfile atualizado para suportar multi-arch (removido alpine)

#### 🌐 Deploy
- URL: https://api.corpohumano3d.mayacrm.shop
- Subdomínio configurado no Traefik
- SSL automático via Let's Encrypt
- Zero downtime deploys (rolling updates)

---

## 📞 Suporte

- **Documentação**: http://localhost:8080/api/v1/swagger-ui.html (local)
- **Documentação**: https://api.corpohumano3d.mayacrm.shop/api/v1/swagger-ui.html (produção)
- **Logs**: `./logs.sh`
- **Email**: contato@lidfe.com

---

**Desenvolvido com ❤️ para o projeto LIDFE**  
**Versão**: 1.0.0  
**Status**: ✅ Pronto para Produção
