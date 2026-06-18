package com.sqnu.server.module.farmland.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 土壤采样记录实体类
 * 记录农田土壤的理化性质采样数据
 */
@Data
@Entity
@Table(name = "soil_sample")
public class SoilSample {

    /** 主键ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 关联地块ID */
    @Column(nullable = false)
    private Long plotId;

    /** 采样编号 */
    @Column(length = 50)
    private String sampleCode;

    /** 采样日期 */
    private LocalDate sampleDate;

    /** 采样深度 */
    @Column(length = 20)
    private String sampleDepth;

    /** 有机质含量（g/kg），精度8,3 */
    @Column(precision = 8, scale = 3)
    private BigDecimal organicMatter;

    /** 全氮含量（g/kg），精度8,3 */
    @Column(precision = 8, scale = 3)
    private BigDecimal totalN;

    /** 有效磷含量（mg/kg），精度8,3 */
    @Column(precision = 8, scale = 3)
    private BigDecimal availableP;

    /** 速效钾含量（mg/kg），精度8,3 */
    @Column(precision = 8, scale = 3)
    private BigDecimal availableK;

    /** 土壤酸碱度（pH值），精度4,2 */
    @Column(precision = 4, scale = 2)
    private BigDecimal ph;

    /** 含盐量（%），精度8,3 */
    @Column(precision = 8, scale = 3)
    private BigDecimal saltContent;

    /** 容重（g/cm³），精度8,3 */
    @Column(precision = 8, scale = 3)
    private BigDecimal bulkDensity;

    /** 微量元素含量（JSON格式存储） */
    @Column(columnDefinition = "TEXT")
    private String traceElements;

    /** 重金属含量（JSON格式存储） */
    @Column(columnDefinition = "TEXT")
    private String heavyMetals;

    /** 检测人员 */
    @Column(length = 50)
    private String tester;

    /** 创建时间 */
    @Column(updatable = false)
    private LocalDateTime createTime;

    @PrePersist
    protected void onCreate() {
        this.createTime = LocalDateTime.now();
    }
}
