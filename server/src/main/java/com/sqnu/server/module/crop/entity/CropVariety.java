package com.sqnu.server.module.crop.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 作物品种实体类
 * 管理农作物品种的基本信息及产量潜力等数据
 */
@Data
@Entity
@Table(name = "crop_variety")
public class CropVariety {

    /** 主键ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 品种名称 */
    @Column(length = 100, nullable = false)
    private String name;

    /** 品种分类：粮食作物/经济作物/油料作物/蔬菜/水果 */
    @Column(length = 50)
    private String category;

    /** 生育期（天） */
    private Integer growthPeriod;

    /** 产量潜力（公斤/亩），精度8,2 */
    @Column(precision = 8, scale = 2)
    private BigDecimal yieldPotential;

    /** 抗病性描述 */
    @Column(length = 200)
    private String diseaseResistance;

    /** 适宜种植区域 */
    @Column(length = 200)
    private String suitableRegion;

    /** 主要特征特性 */
    @Column(columnDefinition = "TEXT")
    private String mainFeatures;

    /** 育种单位 */
    @Column(length = 200)
    private String breedingUnit;

    /** 审定年份 */
    @Column(length = 10)
    private String approvedYear;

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
        if (this.status == null) this.status = 1;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updateTime = LocalDateTime.now();
    }
}
