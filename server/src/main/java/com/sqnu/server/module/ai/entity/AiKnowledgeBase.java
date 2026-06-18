package com.sqnu.server.module.ai.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * AI知识库实体类
 * 存储农业领域的专业知识文档
 */
@Data
@Entity
@Table(name = "ai_knowledge_base")
public class AiKnowledgeBase {

    /** 主键ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 知识标题 */
    @Column(length = 200, nullable = false)
    private String title;

    /** 知识内容 */
    @Column(columnDefinition = "TEXT")
    private String content;

    /** 知识分类：种植技术/施肥管理/病虫害防治/灌溉技术/政策法规/农业气象 */
    @Column(length = 30)
    private String category;

    /** 数据来源 */
    @Column(length = 200)
    private String source;

    /** 关键词（逗号分隔） */
    @Column(length = 500)
    private String keywords;

    /** 浏览次数 */
    @Column(columnDefinition = "int default 0")
    private Integer viewCount;

    /** 状态：0禁用 1启用 */
    @Column(columnDefinition = "int default 1")
    private Integer status;

    /** 创建时间 */
    @Column(updatable = false)
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

    @PrePersist
    protected void onCreate() {
        this.createTime = LocalDateTime.now();
        this.updateTime = LocalDateTime.now();
        if (this.viewCount == null) this.viewCount = 0;
        if (this.status == null) this.status = 1;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updateTime = LocalDateTime.now();
    }
}
