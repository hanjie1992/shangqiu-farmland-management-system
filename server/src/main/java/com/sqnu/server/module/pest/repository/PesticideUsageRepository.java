package com.sqnu.server.module.pest.repository;

import com.sqnu.server.module.pest.entity.PesticideUsage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * 农药使用记录数据访问层
 */
@Repository
public interface PesticideUsageRepository extends JpaRepository<PesticideUsage, Long>, JpaSpecificationExecutor<PesticideUsage> {

    /**
     * 根据地块ID查询农药使用记录
     */
    List<PesticideUsage> findByPlotId(Long plotId);

    /**
     * 根据施用日期范围查询农药使用记录
     */
    List<PesticideUsage> findByApplicationDateBetween(LocalDate startDate, LocalDate endDate);
}
