package com.sqnu.server.module.crop.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 种植计划数据传输对象
 */
@Data
@Schema(description = "种植计划DTO")
public class PlantingPlanDTO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "关联地块ID")
    private Long plotId;

    @Schema(description = "关联品种ID")
    private Long varietyId;

    @Schema(description = "计划年份")
    private Integer planYear;

    @Schema(description = "种植季节")
    private String season;

    @Schema(description = "计划种植面积（亩）")
    private BigDecimal plannedArea;

    @Schema(description = "实际种植面积（亩）")
    private BigDecimal actualArea;

    @Schema(description = "播种日期")
    private LocalDate sowingDate;

    @Schema(description = "预计收获日期")
    private LocalDate expectedHarvestDate;

    @Schema(description = "实际收获日期")
    private LocalDate actualHarvestDate;

    @Schema(description = "计划产量（公斤/亩）")
    private BigDecimal plannedYield;

    @Schema(description = "实际产量（公斤/亩）")
    private BigDecimal actualYield;

    @Schema(description = "负责人")
    private String responsiblePerson;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
