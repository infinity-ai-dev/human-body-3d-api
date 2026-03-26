package com.lidfe.body3d.controller;

import com.lidfe.body3d.dto.ModelResponse;
import com.lidfe.body3d.dto.ModelUploadRequest;
import com.lidfe.body3d.model.Model3D;
import com.lidfe.body3d.service.Model3DService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * Controller REST para gerenciamento de modelos 3D
 */
@RestController
@RequestMapping("/models")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Modelos 3D", description = "Endpoints para gerenciamento de modelos 3D do corpo humano")
public class Model3DController {

    private final Model3DService model3DService;

    /**
     * Upload de um novo modelo 3D
     */
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload de modelo 3D", 
               description = "Faz upload e processa um modelo 3D do corpo humano")
    public ResponseEntity<ModelResponse> uploadModel(
        @Parameter(description = "Arquivo do modelo 3D (GLTF, GLB, OBJ, FBX)")
        @RequestParam("file") MultipartFile file,
        
        @Parameter(description = "Nome do modelo")
        @RequestParam("name") String name,
        
        @Parameter(description = "Descrição do modelo")
        @RequestParam(value = "description", required = false) String description,
        
        @Parameter(description = "Tipo do modelo")
        @RequestParam("type") Model3D.ModelType type,
        
        @Parameter(description = "Condição médica (opcional)")
        @RequestParam(value = "medicalCondition", required = false) Model3D.MedicalCondition medicalCondition,
        
        @Parameter(description = "Severidade da condição (0-100)")
        @RequestParam(value = "severity", required = false) Integer severity,
        
        @Parameter(description = "ID do usuário")
        @RequestParam(value = "userId", required = false) String userId
    ) {
        try {
            ModelUploadRequest request = new ModelUploadRequest();
            request.setName(name);
            request.setDescription(description);
            request.setType(type);
            request.setMedicalCondition(medicalCondition);
            request.setSeverity(severity);
            request.setUserId(userId);

            ModelResponse response = model3DService.uploadModel(file, request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (Exception e) {
            log.error("Erro ao fazer upload do modelo", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Busca modelo por ID
     */
    @GetMapping("/{id}")
    @Operation(summary = "Buscar modelo por ID", 
               description = "Retorna detalhes de um modelo 3D específico")
    public ResponseEntity<ModelResponse> getModel(
        @Parameter(description = "ID do modelo")
        @PathVariable Long id
    ) {
        try {
            ModelResponse response = model3DService.getModelById(id);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Erro ao buscar modelo", e);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Lista todos os modelos ativos
     */
    @GetMapping
    @Operation(summary = "Listar modelos ativos", 
               description = "Retorna lista de todos os modelos 3D ativos")
    public ResponseEntity<List<ModelResponse>> listModels() {
        List<ModelResponse> models = model3DService.listActiveModels();
        return ResponseEntity.ok(models);
    }

    /**
     * Lista modelos por usuário
     */
    @GetMapping("/user/{userId}")
    @Operation(summary = "Listar modelos por usuário", 
               description = "Retorna modelos 3D de um usuário específico")
    public ResponseEntity<List<ModelResponse>> listModelsByUser(
        @Parameter(description = "ID do usuário")
        @PathVariable String userId
    ) {
        List<ModelResponse> models = model3DService.listModelsByUser(userId);
        return ResponseEntity.ok(models);
    }

    /**
     * Lista modelos por tipo
     */
    @GetMapping("/type/{type}")
    @Operation(summary = "Listar modelos por tipo", 
               description = "Retorna modelos 3D de um tipo específico")
    public ResponseEntity<List<ModelResponse>> listModelsByType(
        @Parameter(description = "Tipo do modelo")
        @PathVariable Model3D.ModelType type
    ) {
        List<ModelResponse> models = model3DService.listModelsByType(type);
        return ResponseEntity.ok(models);
    }

    /**
     * Lista modelos por condição médica
     */
    @GetMapping("/condition/{condition}")
    @Operation(summary = "Listar modelos por condição médica", 
               description = "Retorna modelos 3D com uma condição médica específica")
    public ResponseEntity<List<ModelResponse>> listModelsByCondition(
        @Parameter(description = "Condição médica")
        @PathVariable Model3D.MedicalCondition condition
    ) {
        List<ModelResponse> models = model3DService.listModelsByCondition(condition);
        return ResponseEntity.ok(models);
    }

    /**
     * Atualiza condição médica de um modelo
     */
    @PutMapping("/{id}/condition")
    @Operation(summary = "Atualizar condição médica", 
               description = "Atualiza a condição médica e severidade de um modelo")
    public ResponseEntity<ModelResponse> updateMedicalCondition(
        @Parameter(description = "ID do modelo")
        @PathVariable Long id,
        
        @Parameter(description = "Nova condição médica")
        @RequestParam Model3D.MedicalCondition condition,
        
        @Parameter(description = "Severidade (0-100)")
        @RequestParam Integer severity
    ) {
        try {
            ModelResponse response = model3DService.updateMedicalCondition(id, condition, severity);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Erro ao atualizar condição médica", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Deleta um modelo (soft delete)
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Deletar modelo", 
               description = "Desativa um modelo 3D (soft delete)")
    public ResponseEntity<Void> deleteModel(
        @Parameter(description = "ID do modelo")
        @PathVariable Long id
    ) {
        try {
            model3DService.deleteModel(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            log.error("Erro ao deletar modelo", e);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Busca modelos recomendados para um diagnóstico
     */
    @GetMapping("/recommend")
    @Operation(summary = "Recomendar modelos", 
               description = "Recomenda modelos 3D baseado em diagnóstico")
    public ResponseEntity<List<ModelResponse>> recommendModels(
        @Parameter(description = "Diagnóstico do paciente")
        @RequestParam String diagnosis
    ) {
        List<ModelResponse> models = model3DService.getRecommendedModels(diagnosis);
        return ResponseEntity.ok(models);
    }

    /**
     * Busca modelos por LOD level
     */
    @GetMapping("/lod/{lodLevel}")
    @Operation(summary = "Listar modelos por LOD", 
               description = "Retorna modelos 3D de um nível de detalhe específico")
    public ResponseEntity<List<ModelResponse>> listModelsByLOD(
        @Parameter(description = "Nível de detalhe")
        @PathVariable Model3D.LevelOfDetail lodLevel
    ) {
        List<ModelResponse> models = model3DService.listModelsByLOD(lodLevel);
        return ResponseEntity.ok(models);
    }

    /**
     * Busca modelos relacionados (LOD) de um modelo pai
     */
    @GetMapping("/{id}/lod")
    @Operation(summary = "Listar versões LOD de um modelo", 
               description = "Retorna todas as versões LOD (diferentes resoluções) de um modelo")
    public ResponseEntity<List<ModelResponse>> getModelLODVersions(
        @Parameter(description = "ID do modelo pai")
        @PathVariable Long id
    ) {
        List<ModelResponse> models = model3DService.getModelLODVersions(id);
        return ResponseEntity.ok(models);
    }

    /**
     * Busca modelos para um diagnóstico específico (carregamento seletivo)
     */
    @GetMapping("/diagnosis/{diagnosisType}")
    @Operation(summary = "Modelos para diagnóstico", 
               description = "Retorna apenas modelos relevantes para um tipo de diagnóstico específico")
    public ResponseEntity<List<ModelResponse>> getModelsForDiagnosis(
        @Parameter(description = "Tipo de diagnóstico (ex: abdominal, cardiac, neurological)")
        @PathVariable String diagnosisType
    ) {
        List<ModelResponse> models = model3DService.getModelsForDiagnosis(diagnosisType);
        return ResponseEntity.ok(models);
    }

    /**
     * Busca preview de um modelo (versão low-poly para carregamento rápido)
     */
    @GetMapping("/{id}/preview")
    @Operation(summary = "Obter preview do modelo", 
               description = "Retorna versão low-poly (200kb) para carregamento rápido")
    public ResponseEntity<ModelResponse> getModelPreview(
        @Parameter(description = "ID do modelo")
        @PathVariable Long id
    ) {
        ModelResponse response = model3DService.getModelPreview(id);
        return ResponseEntity.ok(response);
    }
}


