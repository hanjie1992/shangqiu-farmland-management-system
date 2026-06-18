package com.sqnu.server.module.pest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 病虫害字典数据传输对象
 */
@Data
@Schema(description = "病虫害字典DTO")
public class PestDiseaseDictDTO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "病虫害名称")
    private String name;

    @Schema(description = "分类")
    private String category;

    @Schema(description = "学名")
    private String scientificName;

    @Schema(description = "危害作物")
    private String targetCrops;

    @Schema(description = "症状描述")
    private String symptoms;

    @Schema(description = "发生规律")
    private String occurrenceRule;

    @Schema(description = "防治方法")
    private String preventionMethods;

    @Schema(description = "推荐农药")
    private String recommendedPesticides;

    @Schema(description = "图片URL")
    private String imageUrl;

    @Schema(description = "严重等级")
    private String severityLevel;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
