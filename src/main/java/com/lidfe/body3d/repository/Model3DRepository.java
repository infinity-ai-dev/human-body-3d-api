package com.lidfe.body3d.repository;

import com.lidfe.body3d.model.Model3D;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository para acesso aos dados de modelos 3D
 */
@Repository
public interface Model3DRepository extends JpaRepository<Model3D, Long> {
    
    /**
     * Busca modelos por tipo
     */
    List<Model3D> findByType(Model3D.ModelType type);
    
    /**
     * Busca modelos por usuário
     */
    List<Model3D> findByUserId(String userId);
    
    /**
     * Busca modelos por condição médica
     */
    List<Model3D> findByMedicalCondition(Model3D.MedicalCondition condition);
    
    /**
     * Busca modelos ativos por usuário
     */
    List<Model3D> findByUserIdAndActiveTrue(String userId);
    
    /**
     * Busca todos os modelos ativos
     */
    List<Model3D> findByActiveTrue();
    
    /**
     * Busca modelos por tipo e condição médica
     */
    List<Model3D> findByTypeAndMedicalCondition(
        Model3D.ModelType type, 
        Model3D.MedicalCondition condition
    );

    /**
     * Busca modelos por LOD level
     */
    List<Model3D> findByLodLevel(Model3D.LevelOfDetail lodLevel);

    /**
     * Busca modelos por parent (modelos LOD relacionados)
     */
    List<Model3D> findByParentModelId(Long parentModelId);

    /**
     * Busca modelos comprimidos com Draco
     */
    List<Model3D> findByDracoCompressedTrue();

    /**
     * Busca modelos por tipo e LOD
     */
    List<Model3D> findByTypeAndLodLevel(
        Model3D.ModelType type,
        Model3D.LevelOfDetail lodLevel
    );
}


