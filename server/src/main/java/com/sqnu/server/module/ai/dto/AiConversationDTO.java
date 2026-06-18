package com.sqnu.server.module.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * AI对话记录数据传输对象
 */
@Data
@Schema(description = "AI对话记录DTO")
public class AiConversationDTO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "会话ID")
    private String sessionId;

    @Schema(description = "用户提问内容")
    private String question;

    @Schema(description = "AI回答内容")
    private String answer;

    @Schema(description = "使用的模型名称")
    private String model;

    @Schema(description = "消耗的Token数量")
    private Integer tokensUsed;

    @Schema(description = "用户评分")
    private Integer rating;

    @Schema(description = "对话类别")
    private String category;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
