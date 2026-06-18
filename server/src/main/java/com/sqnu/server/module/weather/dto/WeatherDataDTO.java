package com.sqnu.server.module.weather.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 气象数据传输对象
 */
@Data
@Schema(description = "气象数据DTO")
public class WeatherDataDTO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "记录日期")
    private LocalDate recordDate;

    @Schema(description = "记录时间")
    private LocalTime recordTime;

    @Schema(description = "当前温度（℃）")
    private BigDecimal temperature;

    @Schema(description = "最高温度（℃）")
    private BigDecimal maxTemperature;

    @Schema(description = "最低温度（℃）")
    private BigDecimal minTemperature;

    @Schema(description = "空气湿度（%）")
    private BigDecimal humidity;

    @Schema(description = "降水量（毫米）")
    private BigDecimal precipitation;

    @Schema(description = "风速（米/秒）")
    private BigDecimal windSpeed;

    @Schema(description = "风向")
    private String windDirection;

    @Schema(description = "日照时数（小时）")
    private BigDecimal sunshineHours;

    @Schema(description = "大气压力（百帕）")
    private BigDecimal pressure;

    @Schema(description = "数据来源")
    private String dataSource;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
