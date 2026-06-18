package com.sqnu.server.module.fertilizer.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 肥料产品创建/更新DTO
 */
@Data
public class FertilizerProductDTO {

    /** 序号 */
    private Integer seqNo;

    /** 企业名称 */
    @NotBlank(message = "企业名称不能为空")
    private String companyName;

    /** 产品名称 */
    @NotBlank(message = "产品名称不能为空")
    private String productName;

    /** 产品形态 */
    private String productForm;

    /** 氮含量百分比 */
    private BigDecimal nPct;

    /** 磷含量百分比 */
    private BigDecimal p2o5Pct;

    /** 钾含量百分比 */
    private BigDecimal k2oPct;

    /** 总无机养分百分比 */
    private BigDecimal totalInorganicPct;

    /** 有机质含量百分比 */
    private BigDecimal organicMatterPct;

    /** 氯离子状态 */
    private String chlorineStatus;

    /** 登记证号 */
    private String regNo;

    /** 发证日期 */
    private LocalDate issueDate;

    /** 有效期截止日期 */
    private LocalDate validUntil;

    /** 省份 */
    private String province;

    /** 产品类别标签 */
    private String categoryLabel;

    /** 聚类标签 */
    private Integer clusterLabel;

    /** 状态 */
    private Integer status;
}
