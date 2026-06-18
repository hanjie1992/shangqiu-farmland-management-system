package com.sqnu.server.module.pest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 农药使用记录数据传输对象
 */
@Data
@Schema(description = "农药使用记录DTO")
public class PesticideUsageDTO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "关联地块ID")
    private Long plotId;

    @Schema(description = "关联种植计划ID")
    private Long planId;

    @Schema(description = "农药名称")
    private String pesticideName;

    @Schema(description = "农药类型")
    private String pesticideType;

    @Schema(description = "有效成分")
    private String activeIngredient;

    @Schema(description = "用量")
    private BigDecimal dosage;

    @Schema(description = "稀释比例")
    private String dilutionRatio;

    @Schema(description = "施用日期")
    private LocalDate applicationDate;

    @Schema(description = "施用方法")
    private String applicationMethod;

    @Schema(description = "防治对象")
    private String targetPest;

    @Schema(description = "安全间隔期（天）")
    private Integer safetyInterval;

    @Schema(description = "操作人员")
    private String operatorName;

    @Schema(description = "施药天气状况")
    private String weatherCondition;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
