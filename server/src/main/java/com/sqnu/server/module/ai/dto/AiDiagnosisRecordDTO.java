package com.sqnu.server.module.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * AI诊断记录数据传输对象
 */
@Data
@Schema(description = "AI诊断记录DTO")
public class AiDiagnosisRecordDTO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "关联地块ID")
    private Long plotId;

    @Schema(description = "上传的图片URL")
    private String imageUrl;

    @Schema(description = "AI诊断结果")
    private String diagnosisResult;

    @Schema(description = "置信度")
    private BigDecimal confidence;

    @Schema(description = "AI建议的处理措施")
    private String suggestedTreatment;

    @Schema(description = "是否已专家确认")
    private Integer isConfirmed;

    @Schema(description = "确认人")
    private String confirmedBy;

    @Schema(description = "专家确认结果")
    private String confirmedResult;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
