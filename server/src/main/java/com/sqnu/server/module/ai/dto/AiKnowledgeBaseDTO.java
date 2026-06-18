package com.sqnu.server.module.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * AI知识库数据传输对象
 */
@Data
@Schema(description = "AI知识库DTO")
public class AiKnowledgeBaseDTO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "知识标题")
    private String title;

    @Schema(description = "知识内容")
    private String content;

    @Schema(description = "知识分类")
    private String category;

    @Schema(description = "数据来源")
    private String source;

    @Schema(description = "关键词")
    private String keywords;

    @Schema(description = "浏览次数")
    private Integer viewCount;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
