package com.sqnu.server.module.irrigation.repository;

import com.sqnu.server.module.irrigation.entity.IrrigationWell;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 灌溉机井数据访问层
 */
@Repository
public interface IrrigationWellRepository extends JpaRepository<IrrigationWell, Long>, JpaSpecificationExecutor<IrrigationWell> {

    /**
     * 根据水源ID查询机井列表
     */
    List<IrrigationWell> findByWaterSourceId(Long waterSourceId);
}
