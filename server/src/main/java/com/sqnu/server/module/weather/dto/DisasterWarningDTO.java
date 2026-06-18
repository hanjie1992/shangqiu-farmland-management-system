package com.sqnu.server.module.weather.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 灾害预警数据传输对象
 */
@Data
@Schema(description = "灾害预警DTO")
public class DisasterWarningDTO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "预警类型")
    private String warningType;

    @Schema(description = "预警等级")
    private String warningLevel;

    @Schema(description = "预警标题")
    private String title;

    @Schema(description = "预警内容")
    private String content;

    @Schema(description = "影响区域")
    private String affectedAreas;

    @Schema(description = "预警发布时间")
    private LocalDateTime warningTime;

    @Schema(description = "预警开始时间")
    private LocalDateTime startTime;

    @Schema(description = "预警结束时间")
    private LocalDateTime endTime;

    @Schema(description = "建议应对措施")
    private String suggestedActions;

    @Schema(description = "是否已发送通知")
    private Integer isSent;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
