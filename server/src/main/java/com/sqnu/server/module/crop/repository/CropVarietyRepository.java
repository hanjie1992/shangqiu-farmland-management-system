package com.sqnu.server.module.crop.repository;

import com.sqnu.server.module.crop.entity.CropVariety;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 作物品种数据访问层
 */
@Repository
public interface CropVarietyRepository extends JpaRepository<CropVariety, Long>, JpaSpecificationExecutor<CropVariety> {

    /**
     * 根据品种分类查询
     */
    List<CropVariety> findByCategory(String category);
}
