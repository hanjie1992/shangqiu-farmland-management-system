package com.sqnu.server.module.fertilizer.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 肥料推荐记录实体类
 */
@Data
@Entity
@Table(name = "fertilizer_recommendation")
public class FertilizerRecommendation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 关联地块ID */
    private Long farmlandId;

    /** 作物类型 */
    @Column(length = 50)
    private String cropType;

    /** 目标产量（公斤/亩） */
    @Column(precision = 8, scale = 2)
    private BigDecimal targetYield;

    /** 土壤氮含量 */
    @Column(precision = 6, scale = 3)
    private BigDecimal soilN;

    /** 土壤磷含量 */
    @Column(precision = 6, scale = 3)
    private BigDecimal soilP;

    /** 土壤钾含量 */
    @Column(precision = 6, scale = 3)
    private BigDecimal soilK;

    /** 土壤有机质含量 */
    @Column(precision = 6, scale = 3)
    private BigDecimal soilOrganic;

    /** 推荐产品列表（JSON格式存储） */
    @Column(columnDefinition = "TEXT")
    private String recommendedProducts;

    /** 基肥推荐 */
    @Column(length = 500)
    private String baseFertilizer;

    /** 追肥推荐 */
    @Column(length = 500)
    private String topDressing;

    /** 总成本估算 */
    @Column(precision = 10, scale = 2)
    private BigDecimal totalCost;

    /** AI模型版本 */
    @Column(length = 20)
    private String aiModelVersion;

    /** 用户ID */
    @Column(nullable = false)
    private Long userId;

    /** 创建时间 */
    @Column(updatable = false)
    private LocalDateTime createTime;

    @PrePersist
    protected void onCreate() {
        this.createTime = LocalDateTime.now();
    }
}
