package com.sqnu.server.module.farmland.repository;

import com.sqnu.server.module.farmland.entity.SoilMoisture;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 土壤墒情数据访问层
 */
@Repository
public interface SoilMoistureRepository extends JpaRepository<SoilMoisture, Long>, JpaSpecificationExecutor<SoilMoisture> {

    /**
     * 根据地块ID和时间范围查询墒情记录
     */
    List<SoilMoisture> findByPlotIdAndRecordTimeBetween(Long plotId, LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 根据地块ID查询最新一条墒情记录
     */
    SoilMoisture findFirstByPlotIdOrderByRecordTimeDesc(Long plotId);
}
