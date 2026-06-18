package com.sqnu.server.module.fertilizer.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

/**
 * 养分统计结果DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NutrientStatDTO {

    /** 分组名称（产品形态/养分区间/类别等） */
    private String group;

    /** 数量 */
    private Long count;

    /** 平均氮含量 */
    private BigDecimal avgN;

    /** 平均磷含量 */
    private BigDecimal avgP;

    /** 平均钾含量 */
    private BigDecimal avgK;

    /** 平均无机养分含量 */
    private BigDecimal avgInorganic;

    /** 平均有机质含量 */
    private BigDecimal avgOrganic;
}
