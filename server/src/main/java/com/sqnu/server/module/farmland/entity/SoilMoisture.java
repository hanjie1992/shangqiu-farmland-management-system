package com.sqnu.server.module.farmland.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 土壤墒情记录实体类
 * 记录不同深度的土壤水分含量及地温数据
 */
@Data
@Entity
@Table(name = "soil_moisture")
public class SoilMoisture {

    /** 主键ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 关联地块ID */
    @Column(nullable = false)
    private Long plotId;

    /** 记录时间 */
    private LocalDateTime recordTime;

    /** 10cm深处土壤含水量（体积含水量%），精度5,2 */
    @Column(precision = 5, scale = 2)
    private BigDecimal depth10cm;

    /** 20cm深处土壤含水量（体积含水量%），精度5,2 */
    @Column(precision = 5, scale = 2)
    private BigDecimal depth20cm;

    /** 40cm深处土壤含水量（体积含水量%），精度5,2 */
    @Column(precision = 5, scale = 2)
    private BigDecimal depth40cm;

    /** 土壤温度（℃），精度5,2 */
    @Column(precision = 5, scale = 2)
    private BigDecimal temperature;

    /** 监测设备ID */
    @Column(length = 50)
    private String deviceId;

    /** 创建时间 */
    @Column(updatable = false)
    private LocalDateTime createTime;

    @PrePersist
    protected void onCreate() {
        this.createTime = LocalDateTime.now();
    }
}
