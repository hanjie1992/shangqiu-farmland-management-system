package com.sqnu.server.module.farmland.repository;

import com.sqnu.server.module.farmland.entity.FarmlandPlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 农田地块数据访问层
 */
@Repository
public interface FarmlandPlotRepository extends JpaRepository<FarmlandPlot, Long>, JpaSpecificationExecutor<FarmlandPlot> {

    /**
     * 根据行政区划代码查询地块列表
     */
    List<FarmlandPlot> findByDistrictCode(String districtCode);

    /**
     * 根据所属组织ID查询地块列表
     */
    List<FarmlandPlot> findByOrgId(Long orgId);
}
