package com.sqnu.server.module.fertilizer.repository;

import com.sqnu.server.module.fertilizer.entity.FertilizerSimilarity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 肥料企业相似度数据访问层
 */
@Repository
public interface FertilizerSimilarityRepository extends JpaRepository<FertilizerSimilarity, Long> {

    /**
     * 根据企业A或企业B的ID查询相似度记录，按Jaccard系数降序排列
     */
    @Query("SELECT s FROM FertilizerSimilarity s WHERE s.companyAId = :companyId OR s.companyBId = :companyId ORDER BY s.jaccardCoefficient DESC")
    List<FertilizerSimilarity> findByCompanyAIdOrCompanyBIdOrderByJaccardCoefficientDesc(@Param("companyId") Long companyId);

    /**
     * 删除指定企业相关的所有相似度记录
     */
    @Query("DELETE FROM FertilizerSimilarity s WHERE s.companyAId = :companyId OR s.companyBId = :companyId")
    void deleteByCompanyId(@Param("companyId") Long companyId);
}
