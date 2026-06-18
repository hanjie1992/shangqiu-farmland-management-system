package com.sqnu.server.module.fertilizer.repository;

import com.sqnu.server.module.fertilizer.entity.FertilizerRecommendation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 肥料推荐记录数据访问层
 */
@Repository
public interface FertilizerRecommendationRepository extends JpaRepository<FertilizerRecommendation, Long> {

    /**
     * 根据用户ID查询推荐记录，按创建时间降序排列
     */
    List<FertilizerRecommendation> findByUserIdOrderByCreateTimeDesc(Long userId);

    /**
     * 根据用户ID分页查询推荐记录
     */
    Page<FertilizerRecommendation> findByUserIdOrderByCreateTimeDesc(Long userId, Pageable pageable);
}
