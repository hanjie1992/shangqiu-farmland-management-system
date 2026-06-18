package com.sqnu.server.module.crop.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 种植计划实体类
 * 记录每块农田每个种植季的种植计划及实际产出
 */
@Data
@Entity
@Table(name = "planting_plan")
public class PlantingPlan {

    /** 主键ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 关联地块ID */
    @Column(nullable = false)
    private Long plotId;

    /** 关联品种ID */
    private Long varietyId;

    /** 计划年份 */
    private Integer planYear;

    /** 种植季节：春播/夏播/秋播/冬播 */
    @Column(length = 20)
    private String season;

    /** 计划种植面积（亩），精度10,2 */
    @Column(precision = 10, scale = 2)
    private BigDecimal plannedArea;

    /** 实际种植面积（亩），精度10,2 */
    @Column(precision = 10, scale = 2)
    private BigDecimal actualArea;

    /** 播种日期 */
    private LocalDate sowingDate;

    /** 预计收获日期 */
    private LocalDate expectedHarvestDate;

    /** 实际收获日期 */
    private LocalDate actualHarvestDate;

    /** 计划产量（公斤/亩），精度8,2 */
    @Column(precision = 8, scale = 2)
    private BigDecimal plannedYield;

    /** 实际产量（公斤/亩），精度8,2 */
    @Column(precision = 8, scale = 2)
    private BigDecimal actualYield;

    /** 负责人 */
    @Column(length = 50)
    private String responsiblePerson;

    /** 状态：PLANNED(计划中)/PLANTING(种植中)/HARVESTED(已收获)/CANCELLED(已取消) */
    @Column(length = 20)
    private String status;

    /** 创建时间 */
    @Column(updatable = false)
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

    @PrePersist
    protected void onCreate() {
        this.createTime = LocalDateTime.now();
        this.updateTime = LocalDateTime.now();
        if (this.status == null) this.status = "PLANNED";
    }

    @PreUpdate
    protected void onUpdate() {
        this.updateTime = LocalDateTime.now();
    }
}
