package com.sqnu.server.module.crop.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 作物生长记录实体类
 * 记录作物在不同生长阶段的生长指标
 */
@Data
@Entity
@Table(name = "crop_growth_record")
public class CropGrowthRecord {

    /** 主键ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 关联种植计划ID */
    @Column(nullable = false)
    private Long planId;

    /** 生长阶段：出苗期/分蘖期/拔节期/抽穗期/灌浆期/成熟期 */
    @Column(length = 30)
    private String growthStage;

    /** 记录日期 */
    private LocalDate recordDate;

    /** 株高（厘米），精度6,2 */
    @Column(precision = 6, scale = 2)
    private BigDecimal height;

    /** 叶龄，精度4,2 */
    @Column(precision = 4, scale = 2)
    private BigDecimal leafAge;

    /** 亩株数/密度 */
    private Integer density;

    /** NDVI植被指数，精度5,3 */
    @Column(precision = 5, scale = 3)
    private BigDecimal ndvi;

    /** 病虫害情况描述 */
    @Column(length = 500)
    private String pestSituation;

    /** 现场照片URL */
    @Column(length = 500)
    private String photoUrl;

    /** 天气概况 */
    @Column(length = 300)
    private String weatherSummary;

    /** 记录人 */
    @Column(length = 50)
    private String recorder;

    /** 创建时间 */
    @Column(updatable = false)
    private LocalDateTime createTime;

    @PrePersist
    protected void onCreate() {
        this.createTime = LocalDateTime.now();
    }
}
