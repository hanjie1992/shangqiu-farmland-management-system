package com.sqnu.server.module.crop.repository;

import com.sqnu.server.module.crop.entity.CropGrowthRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 作物生长记录数据访问层
 */
@Repository
public interface CropGrowthRecordRepository extends JpaRepository<CropGrowthRecord, Long>, JpaSpecificationExecutor<CropGrowthRecord> {

    /**
     * 根据种植计划ID按记录日期排序查询生长记录
     */
    List<CropGrowthRecord> findByPlanIdOrderByRecordDate(Long planId);
}
