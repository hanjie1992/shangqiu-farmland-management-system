package com.sqnu.server.module.ai.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * AI诊断记录实体类
 * 记录用户使用AI图像识别进行病虫害诊断的结果
 */
@Data
@Entity
@Table(name = "ai_diagnosis_record")
public class AiDiagnosisRecord {

    /** 主键ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 用户ID */
    @Column(nullable = false)
    private Long userId;

    /** 关联地块ID */
    private Long plotId;

    /** 上传的图片URL */
    @Column(length = 500)
    private String imageUrl;

    /** AI诊断结果 */
    @Column(length = 200)
    private String diagnosisResult;

    /** 置信度（0-100%），精度5,2 */
    @Column(precision = 5, scale = 2)
    private BigDecimal confidence;

    /** AI建议的处理措施 */
    @Column(columnDefinition = "TEXT")
    private String suggestedTreatment;

    /** 是否已专家确认：0未确认 1已确认 */
    @Column(columnDefinition = "int default 0")
    private Integer isConfirmed;

    /** 确认人 */
    @Column(length = 50)
    private String confirmedBy;

    /** 专家确认结果 */
    @Column(length = 200)
    private String confirmedResult;

    /** 创建时间 */
    @Column(updatable = false)
    private LocalDateTime createTime;

    @PrePersist
    protected void onCreate() {
        this.createTime = LocalDateTime.now();
        if (this.isConfirmed == null) this.isConfirmed = 0;
    }
}
