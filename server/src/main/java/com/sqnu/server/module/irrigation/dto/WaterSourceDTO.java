package com.sqnu.server.module.irrigation.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 水源数据传输对象
 */
@Data
@Schema(description = "水源DTO")
public class WaterSourceDTO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "水源编码")
    private String code;

    @Schema(description = "水源名称")
    private String name;

    @Schema(description = "水源类型")
    private String sourceType;

    @Schema(description = "总库容（立方米）")
    private BigDecimal totalCapacity;

    @Schema(description = "当前库容（立方米）")
    private BigDecimal currentCapacity;

    @Schema(description = "经度")
    private BigDecimal longitude;

    @Schema(description = "纬度")
    private BigDecimal latitude;

    @Schema(description = "所属组织ID")
    private Long orgId;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
