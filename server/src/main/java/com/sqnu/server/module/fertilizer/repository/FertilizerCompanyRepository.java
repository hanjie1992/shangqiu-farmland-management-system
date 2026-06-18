package com.sqnu.server.module.fertilizer.repository;

import com.sqnu.server.module.fertilizer.entity.FertilizerCompany;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 肥料企业数据访问层
 */
@Repository
public interface FertilizerCompanyRepository extends JpaRepository<FertilizerCompany, Long>, JpaSpecificationExecutor<FertilizerCompany> {

    /**
     * 根据企业名称查询企业
     */
    Optional<FertilizerCompany> findByName(String name);

    /**
     * 根据省份查询企业列表
     */
    List<FertilizerCompany> findByProvince(String province);

    /**
     * 查询所有未删除的企业（用于相似度计算）
     */
    List<FertilizerCompany> findByDeleted(Integer deleted);
}
