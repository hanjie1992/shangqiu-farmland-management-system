package com.sqnu.server.module.irrigation.repository;

import com.sqnu.server.module.irrigation.entity.IrrigationRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * 灌溉记录数据访问层
 */
@Repository
public interface IrrigationRecordRepository extends JpaRepository<IrrigationRecord, Long>, JpaSpecificationExecutor<IrrigationRecord> {

    /**
     * 根据地块ID查询灌溉记录
     */
    List<IrrigationRecord> findByPlotId(Long plotId);

    /**
     * 根据灌溉日期范围查询灌溉记录
     */
    List<IrrigationRecord> findByIrrigationDateBetween(LocalDate startDate, LocalDate endDate);
}
