package com.sqnu.server.module.farmland.repository;

import com.sqnu.server.module.farmland.entity.SoilSample;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 土壤采样数据访问层
 */
@Repository
public interface SoilSampleRepository extends JpaRepository<SoilSample, Long>, JpaSpecificationExecutor<SoilSample> {

    /**
     * 根据地块ID按采样日期倒序查询采样记录
     */
    List<SoilSample> findByPlotIdOrderBySampleDateDesc(Long plotId);
}
