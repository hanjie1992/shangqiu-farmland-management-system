package com.sqnu.server.module.crop.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 作物品种数据传输对象
 */
@Data
@Schema(description = "作物品种DTO")
public class CropVarietyDTO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "品种名称")
    private String name;

    @Schema(description = "品种分类")
    private String category;

    @Schema(description = "生育期（天）")
    private Integer growthPeriod;

    @Schema(description = "产量潜力（公斤/亩）")
    private BigDecimal yieldPotential;

    @Schema(description = "抗病性描述")
    private String diseaseResistance;

    @Schema(description = "适宜种植区域")
    private String suitableRegion;

    @Schema(description = "主要特征特性")
    private String mainFeatures;

    @Schema(description = "育种单位")
    private String breedingUnit;

    @Schema(description = "审定年份")
    private String approvedYear;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
