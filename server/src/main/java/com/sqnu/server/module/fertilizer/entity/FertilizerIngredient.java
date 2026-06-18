package com.sqnu.server.module.fertilizer.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 肥料原料成分实体类
 */
@Data
@Entity
@Table(name = "fertilizer_ingredient")
public class FertilizerIngredient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 关联产品ID */
    @Column(nullable = false)
    private Long productId;

    /** 序号 */
    private Integer seqNo;

    /** 原料名称 */
    @Column(length = 200)
    private String ingredientName;

    /** 原料占比百分比 */
    @Column(precision = 6, scale = 3)
    private BigDecimal percentage;

    /** 创建时间 */
    @Column(updatable = false)
    private LocalDateTime createTime;

    @PrePersist
    protected void onCreate() {
        this.createTime = LocalDateTime.now();
    }
}
