package com.sqnu.server.module.crop.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 作物生长记录数据传输对象
 */
@Data
@Schema(description = "作物生长记录DTO")
public class CropGrowthRecordDTO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "关联种植计划ID")
    private Long planId;

    @Schema(description = "生长阶段")
    private String growthStage;

    @Schema(description = "记录日期")
    private LocalDate recordDate;

    @Schema(description = "株高（厘米）")
    private BigDecimal height;

    @Schema(description = "叶龄")
    private BigDecimal leafAge;

    @Schema(description = "密度（亩株数）")
    private Integer density;

    @Schema(description = "NDVI植被指数")
    private BigDecimal ndvi;

    @Schema(description = "病虫害情况描述")
    private String pestSituation;

    @Schema(description = "现场照片URL")
    private String photoUrl;

    @Schema(description = "天气概况")
    private String weatherSummary;

    @Schema(description = "记录人")
    private String recorder;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
