package com.feibaodian.backend.repository;

import com.feibaodian.backend.entity.ClaimMaterial;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 理赔材料Repository
 */
@Repository
public interface ClaimMaterialRepository extends JpaRepository<ClaimMaterial, Long> {

    /**
     * 根据理赔ID查询材料
     */
    List<ClaimMaterial> findByClaim_Id(Long claimId);

    /**
     * 根据理赔ID和材料类型查询
     */
    List<ClaimMaterial> findByClaim_IdAndMaterialType(Long claimId, ClaimMaterial.MaterialType materialType);
}
