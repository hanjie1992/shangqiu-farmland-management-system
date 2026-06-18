package com.sqnu.server.module.fertilizer.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 肥料产品查询筛选DTO
 */
@Data
public class FertilizerQueryDTO {

    /** 关键词（产品名称/企业名称模糊搜索） */
    private String keyword;

    /** 企业名称 */
    private String companyName;

    /** 产品形态 */
    private String productForm;

    /** 产品类别标签 */
    private String categoryLabel;

    /** 聚类标签 */
    private Integer clusterLabel;

    /** 省份 */
    private String province;

    /** 最小总养分含量 */
    private BigDecimal minNutrient;

    /** 最大总养分含量 */
    private BigDecimal maxNutrient;

    /** 发证起始日期 */
    private LocalDate startDate;

    /** 发证截止日期 */
    private LocalDate endDate;
}
