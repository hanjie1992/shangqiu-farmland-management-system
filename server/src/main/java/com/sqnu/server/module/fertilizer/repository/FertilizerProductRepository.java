package com.sqnu.server.module.fertilizer.repository;

import com.sqnu.server.module.fertilizer.entity.FertilizerProduct;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 肥料产品数据访问层
 */
@Repository
public interface FertilizerProductRepository extends JpaRepository<FertilizerProduct, Long>, JpaSpecificationExecutor<FertilizerProduct> {

    /**
     * 根据企业名称查询产品列表
     */
    List<FertilizerProduct> findByCompanyName(String companyName);

    /**
     * 根据聚类标签查询产品列表
     */
    List<FertilizerProduct> findByClusterLabel(Integer clusterLabel);

    /**
     * 根据产品类别标签查询产品列表
     */
    List<FertilizerProduct> findByCategoryLabel(String categoryLabel);

    /**
     * 统计某企业的产品数量
     */
    Long countByCompanyName(String companyName);

    /**
     * 按省份统计产品数量（省份排名用）
     */
    @Query("SELECT p.province, COUNT(p) FROM FertilizerProduct p WHERE p.deleted = 0 GROUP BY p.province ORDER BY COUNT(p) DESC")
    List<Object[]> countByProvinceGroup();

    /**
     * 按发证年份统计产品数量（年度趋势分析）
     */
    @Query("SELECT YEAR(p.issueDate), COUNT(p) FROM FertilizerProduct p WHERE p.issueDate IS NOT NULL AND p.deleted = 0 GROUP BY YEAR(p.issueDate) ORDER BY YEAR(p.issueDate)")
    List<Object[]> countByIssueYear();

    /**
     * 按发证年份和省份统计产品数量
     */
    @Query("SELECT YEAR(p.issueDate), p.province, COUNT(p) FROM FertilizerProduct p WHERE p.issueDate IS NOT NULL AND p.deleted = 0 GROUP BY YEAR(p.issueDate), p.province ORDER BY YEAR(p.issueDate)")
    List<Object[]> countByIssueYearAndProvince();

    /**
     * 按产品类别标签统计产品数量（品类趋势）
     */
    @Query("SELECT p.categoryLabel, YEAR(p.issueDate), COUNT(p) FROM FertilizerProduct p WHERE p.issueDate IS NOT NULL AND p.categoryLabel IS NOT NULL AND p.deleted = 0 GROUP BY p.categoryLabel, YEAR(p.issueDate) ORDER BY YEAR(p.issueDate), p.categoryLabel")
    List<Object[]> countByCategoryAndYear();

    /**
     * 查询有效期在指定日期之后且类别为有机肥的有效产品
     */
    @Query("SELECT p FROM FertilizerProduct p WHERE p.deleted = 0 AND p.status = 1 AND p.categoryLabel = :categoryLabel AND p.validUntil >= :validAfter ORDER BY p.validUntil DESC")
    List<FertilizerProduct> findValidByCategory(@Param("categoryLabel") String categoryLabel, @Param("validAfter") java.time.LocalDate validAfter);

    /**
     * 查询即将过期的产品（有效期在指定日期范围内）
     */
    @Query("SELECT p FROM FertilizerProduct p WHERE p.deleted = 0 AND p.validUntil BETWEEN :start AND :end ORDER BY p.validUntil ASC")
    List<FertilizerProduct> findExpiringSoon(@Param("start") java.time.LocalDate start, @Param("end") java.time.LocalDate end);
}
