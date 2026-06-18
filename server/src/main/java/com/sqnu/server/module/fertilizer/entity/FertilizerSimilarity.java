package com.sqnu.server.module.fertilizer.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 肥料企业相似度实体类（基于Jaccard系数计算企业间相似度）
 */
@Data
@Entity
@Table(name = "fertilizer_similarity")
public class FertilizerSimilarity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 企业A的ID */
    @Column(nullable = false)
    private Long companyAId;

    /** 企业B的ID */
    @Column(nullable = false)
    private Long companyBId;

    /** 企业A名称 */
    @Column(length = 200)
    private String companyAName;

    /** 企业B名称 */
    @Column(length = 200)
    private String companyBName;

    /** Jaccard相似系数（0~1之间） */
    @Column(precision = 6, scale = 4)
    private BigDecimal jaccardCoefficient;

    /** 创建时间 */
    @Column(updatable = false)
    private LocalDateTime createTime;

    @PrePersist
    protected void onCreate() {
        this.createTime = LocalDateTime.now();
    }
}
