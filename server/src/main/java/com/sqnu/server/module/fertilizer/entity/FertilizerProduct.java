package com.sqnu.server.module.fertilizer.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 肥料产品实体类
 */
@Data
@Entity
@Table(name = "fertilizer_product")
public class FertilizerProduct {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 序号 */
    private Integer seqNo;

    /** 企业名称 */
    @Column(length = 200)
    private String companyName;

    /** 产品名称 */
    @Column(length = 200)
    private String productName;

    /** 产品形态（固体/液体/悬浮液等） */
    @Column(length = 50)
    private String productForm;

    /** 氮含量百分比（N%） */
    @Column(precision = 6, scale = 3)
    private BigDecimal nPct;

    /** 磷含量百分比（P2O5%） */
    @Column(precision = 6, scale = 3)
    private BigDecimal p2o5Pct;

    /** 钾含量百分比（K2O%） */
    @Column(precision = 6, scale = 3)
    private BigDecimal k2oPct;

    /** 总无机养分百分比 */
    @Column(precision = 6, scale = 3)
    private BigDecimal totalInorganicPct;

    /** 有机质含量百分比 */
    @Column(precision = 6, scale = 3)
    private BigDecimal organicMatterPct;

    /** 氯离子状态（含氯/低氯/无氯） */
    @Column(length = 20)
    private String chlorineStatus;

    /** 登记证号 */
    @Column(length = 100)
    private String regNo;

    /** 发证日期 */
    private LocalDate issueDate;

    /** 有效期截止日期 */
    private LocalDate validUntil;

    /** 省份 */
    @Column(length = 50)
    private String province;

    /** 产品类别标签（复合肥/有机肥/水溶肥/微生物肥/其他） */
    @Column(length = 50)
    private String categoryLabel;

    /** 聚类标签（K-Means聚类结果） */
    private Integer clusterLabel;

    /** 状态（0禁用 1启用） */
    private Integer status;

    /** 创建时间 */
    @Column(updatable = false)
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

    /** 逻辑删除（0未删除 1已删除） */
    private Integer deleted;

    @PrePersist
    protected void onCreate() {
        this.createTime = LocalDateTime.now();
        this.updateTime = LocalDateTime.now();
        if (this.status == null) this.status = 1;
        if (this.deleted == null) this.deleted = 0;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updateTime = LocalDateTime.now();
    }
}
