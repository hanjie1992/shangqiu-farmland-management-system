package com.sqnu.server.module.fertilizer.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

/**
 * 聚类分析结果DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClusterAnalysisDTO {

    /** 聚类标签 */
    private Integer clusterLabel;

    /** 该聚类的产品数量 */
    private Long count;

    /** 该聚类平均氮含量 */
    private BigDecimal avgN;

    /** 该聚类平均磷含量 */
    private BigDecimal avgP;

    /** 该聚类平均钾含量 */
    private BigDecimal avgK;
}
