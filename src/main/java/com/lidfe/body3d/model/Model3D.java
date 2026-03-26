package com.lidfe.body3d.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Entidade que representa um modelo 3D do corpo humano
 */
@Entity
@Table(name = "models_3d")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Model3D {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(length = 1000)
    private String description;

    /**
     * Tipo do modelo (corpo completo, órgão específico, etc.)
     */
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private ModelType type;

    /**
     * Formato do arquivo (GLTF, GLB, OBJ, FBX)
     */
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private ModelFormat format;

    /**
     * URL do arquivo no Supabase Storage
     */
    @Column(nullable = false)
    private String fileUrl;

    /**
     * URL da thumbnail
     */
    private String thumbnailUrl;

    /**
     * Número de vértices do modelo
     */
    private Integer vertexCount;

    /**
     * Número de polígonos
     */
    private Integer polygonCount;

    /**
     * Tamanho do arquivo em bytes
     */
    private Long fileSize;

    /**
     * Condição médica associada (opcional)
     */
    @Column(name = "medical_condition")
    @Enumerated(EnumType.STRING)
    private MedicalCondition medicalCondition;

    /**
     * Severidade da condição (0-100)
     */
    private Integer severity;

    /**
     * ID do usuário/paciente (integração com o app Flutter)
     */
    private String userId;

    /**
     * Nível de detalhe (LOD)
     */
    @Column(name = "lod_level")
    @Enumerated(EnumType.STRING)
    private LevelOfDetail lodLevel;

    /**
     * ID do modelo pai (para modelos LOD relacionados)
     */
    @Column(name = "parent_model_id")
    private Long parentModelId;

    /**
     * Se o modelo está comprimido com Draco
     */
    @Column(name = "draco_compressed")
    private Boolean dracoCompressed = false;

    /**
     * Taxa de compressão (0.0 a 1.0, onde 0.1 = 90% de redução)
     */
    @Column(name = "compression_ratio")
    private Double compressionRatio;

    /**
     * URL do preview (versão low-poly para carregamento rápido)
     */
    @Column(name = "preview_url")
    private String previewUrl;

    /**
     * Se o modelo está ativo/visível
     */
    @Column(nullable = false)
    private Boolean active = true;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    /**
     * Tipos de modelos 3D
     */
    public enum ModelType {
        FULL_BODY("Corpo Completo"),
        LIVER("Fígado"),
        HEART("Coração"),
        BRAIN("Cérebro"),
        LUNGS("Pulmões"),
        KIDNEY("Rins"),
        STOMACH("Estômago"),
        INTESTINE("Intestino"),
        VASCULAR_SYSTEM("Sistema Vascular"),
        SKELETAL("Esqueleto"),
        MUSCULAR("Sistema Muscular"),
        OTHER("Outro");

        private final String description;

        ModelType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * Formatos de arquivo suportados
     */
    public enum ModelFormat {
        GLTF,  // Formato padrão para web (JSON)
        GLB,   // Formato binário glTF
        OBJ,   // Formato Wavefront OBJ
        FBX    // Formato Autodesk FBX
    }

    /**
     * Nível de detalhe (LOD - Level of Detail)
     */
    public enum LevelOfDetail {
        LOW_POLY("Low Poly - Para visualização geral"),
        MEDIUM("Medium - Para zoom médio"),
        HIGH("High - Para close-up"),
        ULTRA("Ultra - Máxima qualidade");

        private final String description;

        LevelOfDetail(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * Condições médicas visualizáveis
     */
    public enum MedicalCondition {
        HEALTHY("Saudável"),
        FATTY_LIVER("Gordura no Fígado"),
        LIVER_CIRRHOSIS("Cirrose Hepática"),
        INFLAMED_VEIN("Veia Inflamada"),
        VARICOSE_VEINS("Varizes"),
        ANEURYSM("Aneurisma"),
        CORONARY_BLOCKAGE("Obstrução Coronária"),
        PULMONARY_EDEMA("Edema Pulmonar"),
        KIDNEY_STONE("Pedra no Rim"),
        GASTRIC_ULCER("Úlcera Gástrica"),
        BONE_FRACTURE("Fratura Óssea"),
        ARTHRITIS("Artrite"),
        MUSCLE_TEAR("Lesão Muscular"),
        OTHER("Outra Condição");

        private final String description;

        MedicalCondition(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }
}


