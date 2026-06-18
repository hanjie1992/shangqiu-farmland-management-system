package com.sqnu.server.module.ai.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * AI对话记录实体类
 * 记录用户与AI系统的每一次对话信息
 */
@Data
@Entity
@Table(name = "ai_conversation")
public class AiConversation {

    /** 主键ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 用户ID */
    @Column(nullable = false)
    private Long userId;

    /** 会话ID（同一个会话的多次对话共享同一个sessionId） */
    @Column(length = 100)
    private String sessionId;

    /** 用户提问内容 */
    @Column(columnDefinition = "TEXT")
    private String question;

    /** AI回答内容 */
    @Column(columnDefinition = "TEXT")
    private String answer;

    /** 使用的模型名称 */
    @Column(length = 50)
    private String model;

    /** 消耗的Token数量 */
    private Integer tokensUsed;

    /** 用户评分（1-5分） */
    private Integer rating;

    /** 对话类别：施肥咨询/病虫害咨询/种植技术/政策咨询/其他 */
    @Column(length = 30)
    private String category;

    /** 创建时间 */
    @Column(updatable = false)
    private LocalDateTime createTime;

    @PrePersist
    protected void onCreate() {
        this.createTime = LocalDateTime.now();
        if (this.model == null) this.model = "deepseek";
    }
}
