package com.sqnu.server.module.pest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 病虫害监测记录数据传输对象
 */
@Data
@Schema(description = "病虫害监测记录DTO")
public class PestMonitorRecordDTO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "关联地块ID")
    private Long plotId;

    @Schema(description = "关联病虫害ID")
    private Long pestId;

    @Schema(description = "严重程度")
    private String severity;

    @Schema(description = "受影响面积（亩）")
    private BigDecimal affectedArea;

    @Schema(description = "经度")
    private BigDecimal longitude;

    @Schema(description = "纬度")
    private BigDecimal latitude;

    @Schema(description = "现场照片URL")
    private String photoUrl;

    @Schema(description = "描述信息")
    private String description;

    @Schema(description = "上报日期")
    private LocalDate reportDate;

    @Schema(description = "上报人")
    private String reporter;

    @Schema(description = "是否已验证")
    private Integer isVerified;

    @Schema(description = "验证人")
    private String verifiedBy;

    @Schema(description = "防治措施")
    private String controlMeasures;

    @Schema(description = "防治效果")
    private String controlEffect;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
