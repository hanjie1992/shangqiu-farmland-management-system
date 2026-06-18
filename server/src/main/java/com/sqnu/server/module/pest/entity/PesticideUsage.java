package com.sqnu.server.module.pest.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 农药使用记录实体类
 * 记录每次施药的详细信息
 */
@Data
@Entity
@Table(name = "pesticide_usage")
public class PesticideUsage {

    /** 主键ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 关联地块ID */
    @Column(nullable = false)
    private Long plotId;

    /** 关联种植计划ID */
    private Long planId;

    /** 农药名称 */
    @Column(length = 200)
    private String pesticideName;

    /** 农药类型：杀虫剂/杀菌剂/除草剂/杀鼠剂/植物生长调节剂 */
    @Column(length = 50)
    private String pesticideType;

    /** 有效成分 */
    @Column(length = 200)
    private String activeIngredient;

    /** 用量（克/亩或毫升/亩），精度8,2 */
    @Column(precision = 8, scale = 2)
    private BigDecimal dosage;

    /** 稀释比例 */
    @Column(length = 20)
    private String dilutionRatio;

    /** 施用日期 */
    private LocalDate applicationDate;

    /** 施用方法：喷雾/拌种/撒施/灌根/熏蒸 */
    @Column(length = 50)
    private String applicationMethod;

    /** 防治对象 */
    @Column(length = 200)
    private String targetPest;

    /** 安全间隔期（天） */
    private Integer safetyInterval;

    /** 操作人员 */
    @Column(length = 50)
    private String operatorName;

    /** 施药时天气状况 */
    @Column(length = 100)
    private String weatherCondition;

    /** 创建时间 */
    @Column(updatable = false)
    private LocalDateTime createTime;

    @PrePersist
    protected void onCreate() {
        this.createTime = LocalDateTime.now();
    }
}
