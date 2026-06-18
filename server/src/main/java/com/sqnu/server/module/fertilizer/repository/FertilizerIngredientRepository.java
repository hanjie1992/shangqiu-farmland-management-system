package com.sqnu.server.module.fertilizer.repository;

import com.sqnu.server.module.fertilizer.entity.FertilizerIngredient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 肥料原料成分数据访问层
 */
@Repository
public interface FertilizerIngredientRepository extends JpaRepository<FertilizerIngredient, Long> {

    /**
     * 根据产品ID查询原料成分列表
     */
    List<FertilizerIngredient> findByProductId(Long productId);

    /**
     * 根据产品ID删除所有关联原料
     */
    void deleteByProductId(Long productId);
}
