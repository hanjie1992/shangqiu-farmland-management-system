package com.sqnu.server.module.irrigation.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 灌溉机井实体类
 * 记录灌溉机井的基本参数及维护信息
 */
@Data
@Entity
@Table(name = "irrigation_well")
public class IrrigationWell {

    /** 主键ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 关联水源ID */
    private Long waterSourceId;

    /** 机井编码 */
    @Column(length = 50)
    private String code;

    /** 井深（米），精度8,2 */
    @Column(precision = 8, scale = 2)
    private BigDecimal depth;

    /** 出水量（立方米/小时），精度8,2 */
    @Column(precision = 8, scale = 2)
    private BigDecimal waterOutput;

    /** 水泵功率（千瓦），精度8,2 */
    @Column(precision = 8, scale = 2)
    private BigDecimal pumpPower;

    /** 灌溉面积（亩），精度8,2 */
    @Column(precision = 8, scale = 2)
    private BigDecimal irrigationArea;

    /** 建成年份 */
    @Column(length = 10)
    private String constructionYear;

    /** 最近维护日期 */
    private LocalDate lastMaintenance;

    /** 状态：NORMAL(正常)/MAINTENANCE(维护中)/FAULT(故障)/RETIRED(报废) */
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
        if (this.status == null) this.status = "NORMAL";
    }

    @PreUpdate
    protected void onUpdate() {
        this.updateTime = LocalDateTime.now();
    }
}
