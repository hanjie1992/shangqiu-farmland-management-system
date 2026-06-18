package com.sqnu.server.module.irrigation.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 灌溉机井数据传输对象
 */
@Data
@Schema(description = "灌溉机井DTO")
public class IrrigationWellDTO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "关联水源ID")
    private Long waterSourceId;

    @Schema(description = "机井编码")
    private String code;

    @Schema(description = "井深（米）")
    private BigDecimal depth;

    @Schema(description = "出水量（立方米/小时）")
    private BigDecimal waterOutput;

    @Schema(description = "水泵功率（千瓦）")
    private BigDecimal pumpPower;

    @Schema(description = "灌溉面积（亩）")
    private BigDecimal irrigationArea;

    @Schema(description = "建成年份")
    private String constructionYear;

    @Schema(description = "最近维护日期")
    private LocalDate lastMaintenance;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
