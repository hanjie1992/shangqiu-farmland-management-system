package com.sqnu.server.module.farmland.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 农田地块数据传输对象
 */
@Data
@Schema(description = "农田地块DTO")
public class FarmlandPlotDTO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "地块编码")
    private String code;

    @Schema(description = "地块名称")
    private String name;

    @Schema(description = "地块面积（亩）")
    private BigDecimal area;

    @Schema(description = "权属类型")
    private String ownership;

    @Schema(description = "土地类型")
    private String landType;

    @Schema(description = "土壤类型")
    private String soilType;

    @Schema(description = "经度")
    private BigDecimal longitude;

    @Schema(description = "纬度")
    private BigDecimal latitude;

    @Schema(description = "地块边界坐标（GeoJSON）")
    private String boundaryCoords;

    @Schema(description = "详细地址")
    private String address;

    @Schema(description = "行政区划代码")
    private String districtCode;

    @Schema(description = "所属组织ID")
    private Long orgId;

    @Schema(description = "当前种植作物")
    private String currentCrop;

    @Schema(description = "耕地质量等级")
    private Integer qualityGrade;

    @Schema(description = "是否高标准农田")
    private Integer isHighStandard;

    @Schema(description = "灌溉方式")
    private String irrigationType;

    @Schema(description = "排水条件")
    private String drainageCondition;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "描述信息")
    private String description;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
