package com.sqnu.server.module.irrigation.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 灌溉记录数据传输对象
 */
@Data
@Schema(description = "灌溉记录DTO")
public class IrrigationRecordDTO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "关联地块ID")
    private Long plotId;

    @Schema(description = "关联机井ID")
    private Long wellId;

    @Schema(description = "灌溉日期")
    private LocalDate irrigationDate;

    @Schema(description = "灌溉用水量（立方米）")
    private BigDecimal waterVolume;

    @Schema(description = "灌溉方式")
    private String irrigationMethod;

    @Schema(description = "灌溉时长（小时）")
    private BigDecimal durationHours;

    @Schema(description = "操作人员")
    private String operator;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
