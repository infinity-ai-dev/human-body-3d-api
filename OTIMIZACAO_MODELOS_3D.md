# 🎯 Otimização de Modelos 3D Anatômicos - Relação com a API

## 📋 Resumo Executivo

Este documento relaciona as melhores práticas de otimização de modelos 3D anatômicos (pesquisa realizada) com a API 3D atual do projeto, identificando oportunidades de melhoria e implementação.

---

## 🔍 Análise: Estado Atual da API vs. Recomendações

### ✅ O que a API já suporta:

1. **Formatos Eficientes** ✅
   - Suporta GLTF/GLB (formato padrão para web)
   - Configuração em `Model3D.ModelFormat`
   - Limites de tamanho: 50MB (configurável)

2. **Estrutura Modular** ✅
   - Tipos de modelos separados (`ModelType`: FULL_BODY, LIVER, HEART, etc.)
   - Permite carregamento seletivo por tipo
   - Endpoint `/models/type/{type}` para filtrar

3. **Metadados de Performance** ✅
   - Campos `vertexCount` e `polygonCount` no modelo
   - Limites configuráveis: `max-vertices: 1000000`, `max-polygons: 500000`
   - Campo `fileSize` para monitoramento

4. **Condições Médicas** ✅
   - Enum `MedicalCondition` com condições específicas
   - Campo `severity` (0-100) para intensidade
   - Endpoint para atualizar condições dinamicamente

5. **Sistema de Camadas** ✅ (Parcial)
   - Modelos separados por sistema (esquelético, muscular, vascular)
   - Permite carregamento on-demand por tipo

---

## 🚀 Oportunidades de Melhoria Baseadas na Pesquisa

### 1. **LOD (Level of Detail) - PRIORIDADE ALTA**

**Recomendação da Pesquisa:**
> Criar versões diferentes do mesmo modelo (alta/baixa resolução) para diferentes distâncias de visualização.

**Implementação na API:**

#### 1.1. Adicionar campo LOD ao modelo:

```java
// Model3D.java - Adicionar enum
public enum LevelOfDetail {
    LOW_POLY("Low Poly - Para visualização geral", 0),
    MEDIUM("Medium - Para zoom médio", 1),
    HIGH("High - Para close-up", 2),
    ULTRA("Ultra - Máxima qualidade", 3);
}
```

#### 1.2. Estrutura de dados:

```java
// Adicionar ao Model3D.java
@Column(name = "lod_level")
@Enumerated(EnumType.STRING)
private LevelOfDetail lodLevel;

@Column(name = "parent_model_id")
private Long parentModelId; // Referência ao modelo base
```

#### 1.3. Endpoint para buscar LOD específico:

```java
// Model3DController.java
@GetMapping("/{id}/lod/{lodLevel}")
public ResponseEntity<ModelResponse> getModelByLOD(
    @PathVariable Long id,
    @PathVariable LevelOfDetail lodLevel
) {
    // Busca versão LOD específica ou retorna a mais próxima
}
```

---

### 2. **Compressão Draco - PRIORIDADE ALTA**

**Recomendação da Pesquisa:**
> Aplicar compressão Draco para reduzir tamanho em até 90% sem perder qualidade.

**Implementação:**

#### 2.1. Adicionar flag de compressão:

```java
// Model3D.java
@Column(name = "draco_compressed")
private Boolean dracoCompressed = false;

@Column(name = "compression_ratio")
private Double compressionRatio; // Ex: 0.1 = 90% de redução
```

#### 2.2. Processamento com Draco:

```java
// Model3DProcessingService.java - Melhorar método optimizeModel()
private Model3DProcessResult optimizeModel(File sourceFile, Model3D.ModelFormat targetFormat) {
    // 1. Validar modelo
    // 2. Aplicar compressão Draco se formato for GLB/GLTF
    // 3. Calcular compressionRatio
    // 4. Salvar versão comprimida
}
```

**Ferramenta recomendada:** `gltf-pipeline` (Node.js) ou `gltf-transform` (Java)

---

### 3. **Sistema de Visualização em Camadas - PRIORIDADE MÉDIA**

**Recomendação da Pesquisa:**
> Carregar apenas o sistema necessário (ex: se diagnóstico é abdominal, não carregar pés/mãos).

**Implementação:**

#### 3.1. Endpoint para carregamento seletivo:

```java
// Model3DController.java
@GetMapping("/systems")
@Operation(summary = "Listar sistemas disponíveis")
public ResponseEntity<List<SystemInfo>> listSystems() {
    // Retorna lista de sistemas (esquelético, muscular, vascular, etc.)
}

@GetMapping("/systems/{systemName}/models")
public ResponseEntity<List<ModelResponse>> getModelsBySystem(
    @PathVariable String systemName
) {
    // Retorna apenas modelos do sistema específico
}
```

#### 3.2. Endpoint para diagnóstico específico:

```java
@GetMapping("/diagnosis/{diagnosisType}")
public ResponseEntity<DiagnosisModelsResponse> getModelsForDiagnosis(
    @PathVariable String diagnosisType // Ex: "abdominal", "cardiac", "neurological"
) {
    // Retorna apenas modelos relevantes para o diagnóstico
    // Ex: diagnóstico abdominal → apenas tronco, abdômen, órgãos internos
}
```

---

### 4. **Shaders para Alterações Clínicas - PRIORIDADE ALTA**

**Recomendação da Pesquisa:**
> Usar shaders (GLSL) para aplicar alterações visuais dinamicamente sem criar novas texturas.

**Implementação:**

#### 4.1. Estrutura de dados para alterações:

```java
// Nova entidade: Model3DAlteration.java
@Entity
@Table(name = "model_3d_alterations")
public class Model3DAlteration {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "model_id")
    private Model3D model;
    
    // Coordenadas da alteração (x, y, z)
    private Double positionX;
    private Double positionY;
    private Double positionZ;
    
    // Tipo de alteração visual
    @Enumerated(EnumType.STRING)
    private AlterationType type; // INFLAMMATION, FRACTURE, TUMOR, etc.
    
    // Parâmetros do shader
    private String shaderParams; // JSON com parâmetros (cor, intensidade, etc.)
    
    // Severidade (0-100)
    private Integer severity;
}
```

#### 4.2. Endpoint para aplicar alterações:

```java
// Model3DController.java
@PostMapping("/{id}/alterations")
public ResponseEntity<ModelResponse> addAlteration(
    @PathVariable Long id,
    @RequestBody AlterationRequest request
) {
    // Adiciona alteração visual ao modelo
    // Retorna modelo com informações de shader
}

@GetMapping("/{id}/alterations")
public ResponseEntity<List<AlterationResponse>> getAlterations(
    @PathVariable Long id
) {
    // Retorna todas as alterações visuais do modelo
}
```

#### 4.3. Resposta inclui parâmetros de shader:

```json
{
  "id": 1,
  "name": "Fígado com Gordura",
  "fileUrl": "https://files.mayacrm.shop/human-body-3d/liver.glb",
  "alterations": [
    {
      "position": { "x": 0.5, "y": 0.3, "z": 0.2 },
      "type": "FATTY_LIVER",
      "severity": 75,
      "shaderParams": {
        "color": "#FFD700",
        "intensity": 0.8,
        "pulsation": true
      }
    }
  ]
}
```

---

### 5. **Carregamento Progressivo - PRIORIDADE MÉDIA**

**Recomendação da Pesquisa:**
> Carregar versão low-poly primeiro, depois texturas e detalhes em segundo plano.

**Implementação:**

#### 5.1. Endpoint para versão simplificada:

```java
// Model3DController.java
@GetMapping("/{id}/preview")
public ResponseEntity<ModelResponse> getPreview(
    @PathVariable Long id
) {
    // Retorna versão low-poly (200kb) para carregamento rápido
    // Cliente carrega isso primeiro, depois faz request para versão completa
}
```

#### 5.2. Estrutura de resposta com níveis:

```json
{
  "id": 1,
  "name": "Corpo Humano Completo",
  "previewUrl": "https://files.mayacrm.shop/human-body-3d/body-preview.glb",
  "fullUrl": "https://files.mayacrm.shop/human-body-3d/body-full.glb",
  "loadProgress": {
    "previewLoaded": true,
    "texturesLoaded": false,
    "fullModelLoaded": false
  }
}
```

---

### 6. **Picking e Interatividade (Raycasting) - PRIORIDADE BAIXA**

**Recomendação da Pesquisa:**
> Criar "caixas de colisão" simples para identificar cliques em órgãos.

**Implementação:**

#### 6.1. Estrutura de dados para bounding boxes:

```java
// Nova entidade: Model3DBoundingBox.java
@Entity
@Table(name = "model_3d_bounding_boxes")
public class Model3DBoundingBox {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "model_id")
    private Model3D model;
    
    // Nome da parte (ex: "Femur_L", "Heart_Atrium")
    private String partName;
    
    // Coordenadas da bounding box
    private Double minX, minY, minZ;
    private Double maxX, maxY, maxZ;
}
```

#### 6.2. Endpoint para bounding boxes:

```java
@GetMapping("/{id}/bounding-boxes")
public ResponseEntity<List<BoundingBoxResponse>> getBoundingBoxes(
    @PathVariable Long id
) {
    // Retorna caixas de colisão para raycasting no cliente
}
```

---

### 7. **Divisão por Sistemas (Assets Separados) - PRIORIDADE ALTA**

**Recomendação da Pesquisa:**
> Dividir corpo em arquivos .glb independentes por sistema.

**Implementação:**

#### 7.1. Endpoint para sistema completo:

```java
// Model3DController.java
@GetMapping("/systems/{systemName}/complete")
public ResponseEntity<SystemModelsResponse> getCompleteSystem(
    @PathVariable String systemName // Ex: "skeletal", "muscular", "vascular"
) {
    // Retorna todos os modelos do sistema + informações de montagem
    // Cliente monta o sistema completo no Three.js
}
```

#### 7.2. Resposta estruturada:

```json
{
  "systemName": "skeletal",
  "models": [
    {
      "id": 1,
      "name": "Crânio",
      "fileUrl": "...",
      "position": { "x": 0, "y": 1.7, "z": 0 },
      "rotation": { "x": 0, "y": 0, "z": 0 }
    },
    {
      "id": 2,
      "name": "Coluna Vertebral",
      "fileUrl": "...",
      "position": { "x": 0, "y": 0.9, "z": 0 }
    }
  ],
  "assemblyInstructions": {
    "centerPoint": { "x": 0, "y": 0.9, "z": 0 },
    "scale": 1.0
  }
}
```

---

## 📊 Priorização de Implementação

### Fase 1 (Imediato - 1-2 semanas):
1. ✅ **Compressão Draco** - Reduz tamanho drasticamente
2. ✅ **Sistema de LOD** - Permite carregamento progressivo
3. ✅ **Shaders para alterações** - Essencial para diagnóstico visual

### Fase 2 (Curto prazo - 1 mês):
4. ✅ **Divisão por sistemas** - Melhora performance
5. ✅ **Carregamento progressivo** - Melhora UX
6. ✅ **Endpoint de diagnóstico** - Carregamento seletivo

### Fase 3 (Médio prazo - 2-3 meses):
7. ✅ **Bounding boxes** - Interatividade avançada
8. ✅ **Otimização de texturas** - Normal maps, PBR
9. ✅ **Cache inteligente** - Reduz requisições

---

## 🔧 Configurações Recomendadas

### application.yml - Adicionar:

```yaml
app:
  model3d:
    # Compressão
    draco-compression: true
    draco-compression-level: 7 # 0-10, 7 = bom equilíbrio
    
    # LOD
    lod-levels: [LOW_POLY, MEDIUM, HIGH, ULTRA]
    default-lod: MEDIUM
    
    # Carregamento progressivo
    preview-enabled: true
    preview-max-size-kb: 200
    
    # Sistemas
    systems:
      - skeletal
      - muscular
      - vascular
      - nervous
      - organs
    
    # Shaders
    shader-alterations-enabled: true
    shader-types: [INFLAMMATION, FRACTURE, TUMOR, SWELLING]
```

---

## 📝 Exemplo de Fluxo Completo

### 1. Cliente solicita modelo para diagnóstico abdominal:

```http
GET /api/v1/models/diagnosis/abdominal
```

### 2. API retorna apenas modelos relevantes:

```json
{
  "diagnosis": "abdominal",
  "models": [
    {
      "id": 1,
      "type": "STOMACH",
      "previewUrl": ".../stomach-preview.glb", // 200kb
      "fullUrl": ".../stomach-full.glb", // 5MB
      "lodLevel": "MEDIUM",
      "dracoCompressed": true,
      "compressionRatio": 0.15
    },
    {
      "id": 2,
      "type": "LIVER",
      "previewUrl": ".../liver-preview.glb",
      "fullUrl": ".../liver-full.glb",
      "alterations": [
        {
          "type": "FATTY_LIVER",
          "severity": 60,
          "shaderParams": { "color": "#FFD700", "intensity": 0.6 }
        }
      ]
    }
  ]
}
```

### 3. Cliente carrega preview primeiro, depois full:

```javascript
// 1. Carregar preview (rápido)
const preview = await loadModel(model.previewUrl);

// 2. Mostrar preview imediatamente
scene.add(preview);

// 3. Carregar versão completa em background
const full = await loadModel(model.fullUrl);

// 4. Substituir preview por full quando pronto
scene.remove(preview);
scene.add(full);
```

---

## 🎯 Conclusão

A API atual já possui uma base sólida com:
- ✅ Suporte a formatos eficientes (GLTF/GLB)
- ✅ Estrutura modular por tipo
- ✅ Sistema de condições médicas
- ✅ Metadados de performance

**Próximos passos recomendados:**
1. Implementar compressão Draco no processamento
2. Adicionar sistema de LOD
3. Criar endpoints para shaders de alterações
4. Implementar carregamento progressivo

Essas melhorias transformarão a API em uma solução completa para visualização médica otimizada, seguindo as melhores práticas da indústria.

---

**Última atualização**: Relação criada entre pesquisa de otimização e API atual
