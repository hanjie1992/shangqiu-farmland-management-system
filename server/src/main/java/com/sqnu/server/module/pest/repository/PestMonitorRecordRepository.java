package com.sqnu.server.module.pest.repository;

import com.sqnu.server.module.pest.entity.PestMonitorRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * 病虫害监测记录数据访问层
 */
@Repository
public interface PestMonitorRecordRepository extends JpaRepository<PestMonitorRecord, Long>, JpaSpecificationExecutor<PestMonitorRecord> {

    /**
     * 根据地块ID查询监测记录
     */
    List<PestMonitorRecord> findByPlotId(Long plotId);

    /**
     * 根据病虫害ID查询监测记录
     */
    List<PestMonitorRecord> findByPestId(Long pestId);

    /**
     * 根据上报日期范围查询监测记录
     */
    List<PestMonitorRecord> findByReportDateBetween(LocalDate startDate, LocalDate endDate);
}
