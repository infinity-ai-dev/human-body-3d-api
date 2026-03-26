package com.lidfe.body3d.dto;

import com.lidfe.body3d.model.Model3D;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO de resposta com informações do modelo 3D
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ModelResponse {
    private Long id;
    private String name;
    private String description;
    private Model3D.ModelType type;
    private Model3D.ModelFormat format;
    private String fileUrl;
    private String thumbnailUrl;
    private Integer vertexCount;
    private Integer polygonCount;
    private Long fileSize;
    private Model3D.MedicalCondition medicalCondition;
    private Integer severity;
    private Model3D.LevelOfDetail lodLevel;
    private Long parentModelId;
    private Boolean dracoCompressed;
    private Double compressionRatio;
    private String previewUrl;
    private String userId;
    private Boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /**
     * Converte Model3D para ModelResponse
     */
    public static ModelResponse fromEntity(Model3D model) {
        return ModelResponse.builder()
            .id(model.getId())
            .name(model.getName())
            .description(model.getDescription())
            .type(model.getType())
            .format(model.getFormat())
            .fileUrl(model.getFileUrl())
            .thumbnailUrl(model.getThumbnailUrl())
            .vertexCount(model.getVertexCount())
            .polygonCount(model.getPolygonCount())
            .fileSize(model.getFileSize())
            .medicalCondition(model.getMedicalCondition())
            .severity(model.getSeverity())
            .lodLevel(model.getLodLevel())
            .parentModelId(model.getParentModelId())
            .dracoCompressed(model.getDracoCompressed())
            .compressionRatio(model.getCompressionRatio())
            .previewUrl(model.getPreviewUrl())
            .userId(model.getUserId())
            .active(model.getActive())
            .createdAt(model.getCreatedAt())
            .updatedAt(model.getUpdatedAt())
            .build();
    }
}


