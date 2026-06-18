package com.sqnu.server.module.farmland.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 土壤墒情记录数据传输对象
 */
@Data
@Schema(description = "土壤墒情DTO")
public class SoilMoistureDTO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "关联地块ID")
    private Long plotId;

    @Schema(description = "记录时间")
    private LocalDateTime recordTime;

    @Schema(description = "10cm深度土壤含水量（%）")
    private BigDecimal depth10cm;

    @Schema(description = "20cm深度土壤含水量（%）")
    private BigDecimal depth20cm;

    @Schema(description = "40cm深度土壤含水量（%）")
    private BigDecimal depth40cm;

    @Schema(description = "土壤温度（℃）")
    private BigDecimal temperature;

    @Schema(description = "监测设备ID")
    private String deviceId;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
