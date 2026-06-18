package com.sqnu.server.module.irrigation.repository;

import com.sqnu.server.module.irrigation.entity.WaterSource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

/**
 * 水源数据访问层
 */
@Repository
public interface WaterSourceRepository extends JpaRepository<WaterSource, Long>, JpaSpecificationExecutor<WaterSource> {
}
