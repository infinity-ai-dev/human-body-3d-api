package com.lidfe.body3d.service;

import com.lidfe.body3d.dto.Model3DProcessResult;
import com.lidfe.body3d.dto.ModelResponse;
import com.lidfe.body3d.dto.ModelUploadRequest;
import com.lidfe.body3d.model.Model3D;
import com.lidfe.body3d.repository.Model3DRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Serviço principal para gerenciamento de modelos 3D
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class Model3DService {

    private final Model3DRepository model3DRepository;
    private final Model3DProcessingService processingService;
    private final SupabaseStorageService storageService;

    /**
     * Upload e processamento de um novo modelo 3D
     */
    @Transactional
    public ModelResponse uploadModel(MultipartFile file, ModelUploadRequest request) {
        try {
            log.info("Iniciando upload do modelo: {}", request.getName());

            // Determinar formato de saída (sempre GLTF para web)
            Model3D.ModelFormat targetFormat = Model3D.ModelFormat.GLTF;

            // Processar modelo
            Model3DProcessResult processResult = processingService.processModel(file, targetFormat);
            
            if (!processResult.isSuccess()) {
                throw new RuntimeException(processResult.getError());
            }

            // Upload para Supabase Storage
            String storageUrl = storageService.uploadFile(
                processResult.getProcessedFileUrl(), 
                file.getOriginalFilename()
            );

            // Criar entidade no banco
            Model3D model = Model3D.builder()
                .name(request.getName())
                .description(request.getDescription())
                .type(request.getType())
                .format(targetFormat)
                .fileUrl(storageUrl)
                .thumbnailUrl(processResult.getThumbnailUrl())
                .vertexCount(processResult.getVertexCount())
                .polygonCount(processResult.getPolygonCount())
                .fileSize(processResult.getFileSize())
                .medicalCondition(request.getMedicalCondition())
                .severity(request.getSeverity())
                .userId(request.getUserId())
                .active(true)
                .build();

            model = model3DRepository.save(model);
            log.info("Modelo salvo com sucesso. ID: {}", model.getId());

            return ModelResponse.fromEntity(model);

        } catch (Exception e) {
            log.error("Erro ao fazer upload do modelo", e);
            throw new RuntimeException("Erro ao fazer upload: " + e.getMessage(), e);
        }
    }

    /**
     * Busca modelo por ID
     */
    public ModelResponse getModelById(Long id) {
        Model3D model = model3DRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Modelo não encontrado: " + id));
        return ModelResponse.fromEntity(model);
    }

    /**
     * Lista todos os modelos ativos
     */
    public List<ModelResponse> listActiveModels() {
        return model3DRepository.findByActiveTrue().stream()
            .map(ModelResponse::fromEntity)
            .collect(Collectors.toList());
    }

    /**
     * Lista modelos por usuário
     */
    public List<ModelResponse> listModelsByUser(String userId) {
        return model3DRepository.findByUserIdAndActiveTrue(userId).stream()
            .map(ModelResponse::fromEntity)
            .collect(Collectors.toList());
    }

    /**
     * Lista modelos por tipo
     */
    public List<ModelResponse> listModelsByType(Model3D.ModelType type) {
        return model3DRepository.findByType(type).stream()
            .map(ModelResponse::fromEntity)
            .collect(Collectors.toList());
    }

    /**
     * Lista modelos por condição médica
     */
    public List<ModelResponse> listModelsByCondition(Model3D.MedicalCondition condition) {
        return model3DRepository.findByMedicalCondition(condition).stream()
            .map(ModelResponse::fromEntity)
            .collect(Collectors.toList());
    }

    /**
     * Atualiza condição médica de um modelo
     */
    @Transactional
    public ModelResponse updateMedicalCondition(
        Long modelId, 
        Model3D.MedicalCondition condition,
        Integer severity
    ) {
        Model3D model = model3DRepository.findById(modelId)
            .orElseThrow(() -> new RuntimeException("Modelo não encontrado: " + modelId));

        model.setMedicalCondition(condition);
        model.setSeverity(severity);
        model = model3DRepository.save(model);

        log.info("Condição médica atualizada para modelo {}: {} ({}%)", 
            modelId, condition, severity);

        return ModelResponse.fromEntity(model);
    }

    /**
     * Deleta um modelo (soft delete)
     */
    @Transactional
    public void deleteModel(Long id) {
        Model3D model = model3DRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Modelo não encontrado: " + id));
        
        model.setActive(false);
        model3DRepository.save(model);
        
        log.info("Modelo {} desativado", id);
    }

    /**
     * Busca modelos recomendados baseados em diagnóstico
     */
    public List<ModelResponse> getRecommendedModels(String diagnosis) {
        // TODO: Implementar lógica de recomendação baseada em IA/ML
        // Por enquanto, retorna modelos mais recentes
        return listActiveModels();
    }

    /**
     * Lista modelos por LOD level
     */
    public List<ModelResponse> listModelsByLOD(Model3D.LevelOfDetail lodLevel) {
        return model3DRepository.findByLodLevel(lodLevel).stream()
            .map(ModelResponse::fromEntity)
            .collect(Collectors.toList());
    }

    /**
     * Busca versões LOD de um modelo pai
     */
    public List<ModelResponse> getModelLODVersions(Long parentId) {
        return model3DRepository.findByParentModelId(parentId).stream()
            .map(ModelResponse::fromEntity)
            .collect(Collectors.toList());
    }

    /**
     * Busca modelos para um diagnóstico específico (carregamento seletivo)
     */
    public List<ModelResponse> getModelsForDiagnosis(String diagnosisType) {
        // Mapear tipos de diagnóstico para tipos de modelos relevantes
        List<Model3D.ModelType> relevantTypes = mapDiagnosisToModelTypes(diagnosisType);
        
        return model3DRepository.findByActiveTrue().stream()
            .filter(model -> relevantTypes.contains(model.getType()))
            .map(ModelResponse::fromEntity)
            .collect(Collectors.toList());
    }

    /**
     * Obtém preview de um modelo (versão low-poly)
     */
    public ModelResponse getModelPreview(Long id) {
        Model3D model = model3DRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Modelo não encontrado: " + id));
        
        // Se o modelo tem preview URL, retornar modelo com preview
        // Caso contrário, buscar versão LOW_POLY relacionada
        if (model.getPreviewUrl() != null && !model.getPreviewUrl().isEmpty()) {
            ModelResponse response = ModelResponse.fromEntity(model);
            response.setFileUrl(model.getPreviewUrl());
            return response;
        }
        
        // Buscar versão LOW_POLY relacionada
        List<Model3D> lodVersions = model3DRepository.findByParentModelId(id);
        Model3D lowPolyVersion = lodVersions.stream()
            .filter(m -> m.getLodLevel() == Model3D.LevelOfDetail.LOW_POLY)
            .findFirst()
            .orElse(model); // Fallback para o modelo original
        
        return ModelResponse.fromEntity(lowPolyVersion);
    }

    /**
     * Mapeia tipo de diagnóstico para tipos de modelos relevantes
     */
    private List<Model3D.ModelType> mapDiagnosisToModelTypes(String diagnosisType) {
        String normalized = diagnosisType.toLowerCase();
        
        if (normalized.contains("abdominal") || normalized.contains("abdomen")) {
            return List.of(
                Model3D.ModelType.STOMACH,
                Model3D.ModelType.LIVER,
                Model3D.ModelType.INTESTINE,
                Model3D.ModelType.KIDNEY
            );
        } else if (normalized.contains("cardiac") || normalized.contains("heart") || normalized.contains("coração")) {
            return List.of(
                Model3D.ModelType.HEART,
                Model3D.ModelType.VASCULAR_SYSTEM
            );
        } else if (normalized.contains("neurological") || normalized.contains("brain") || normalized.contains("cérebro")) {
            return List.of(
                Model3D.ModelType.BRAIN,
                Model3D.ModelType.VASCULAR_SYSTEM
            );
        } else if (normalized.contains("respiratory") || normalized.contains("lung") || normalized.contains("pulmão")) {
            return List.of(
                Model3D.ModelType.LUNGS,
                Model3D.ModelType.VASCULAR_SYSTEM
            );
        } else if (normalized.contains("skeletal") || normalized.contains("bone") || normalized.contains("osso")) {
            return List.of(
                Model3D.ModelType.SKELETAL,
                Model3D.ModelType.FULL_BODY
            );
        } else if (normalized.contains("muscular") || normalized.contains("muscle") || normalized.contains("músculo")) {
            return List.of(
                Model3D.ModelType.MUSCULAR,
                Model3D.ModelType.FULL_BODY
            );
        }
        
        // Padrão: retornar corpo completo
        return List.of(Model3D.ModelType.FULL_BODY);
    }
}


