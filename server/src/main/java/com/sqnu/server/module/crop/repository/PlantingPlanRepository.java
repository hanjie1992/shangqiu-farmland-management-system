package com.sqnu.server.module.crop.repository;

import com.sqnu.server.module.crop.entity.PlantingPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 种植计划数据访问层
 */
@Repository
public interface PlantingPlanRepository extends JpaRepository<PlantingPlan, Long>, JpaSpecificationExecutor<PlantingPlan> {

    /**
     * 根据地块ID查询种植计划
     */
    List<PlantingPlan> findByPlotId(Long plotId);

    /**
     * 根据计划年份查询种植计划
     */
    List<PlantingPlan> findByPlanYear(Integer planYear);

    /**
     * 根据状态查询种植计划
     */
    List<PlantingPlan> findByStatus(String status);
}
