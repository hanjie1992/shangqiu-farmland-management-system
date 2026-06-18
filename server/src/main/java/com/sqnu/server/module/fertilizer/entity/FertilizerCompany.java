package com.sqnu.server.module.fertilizer.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 肥料企业实体类
 */
@Data
@Entity
@Table(name = "fertilizer_company")
public class FertilizerCompany {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 企业名称 */
    @Column(nullable = false, unique = true, length = 200)
    private String name;

    /** 产品数量 */
    private Integer productCount;

    /** 所在省份 */
    @Column(length = 50)
    private String province;

    /** 企业地址 */
    @Column(length = 300)
    private String address;

    /** 联系人 */
    @Column(length = 50)
    private String contactPerson;

    /** 联系电话 */
    @Column(length = 20)
    private String contactPhone;

    /** 统一社会信用代码 */
    @Column(length = 50)
    private String creditCode;

    /** 经营范围 */
    @Column(length = 500)
    private String businessScope;

    /** 成立日期 */
    private LocalDate establishedDate;

    /** 平均氮含量百分比 */
    @Column(precision = 6, scale = 3)
    private BigDecimal avgNPct;

    /** 平均磷含量百分比 */
    @Column(precision = 6, scale = 3)
    private BigDecimal avgPPct;

    /** 平均钾含量百分比 */
    @Column(precision = 6, scale = 3)
    private BigDecimal avgKPct;

    /** 主要产品类别（多个用逗号分隔） */
    @Column(length = 200)
    private String mainCategories;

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
        if (this.productCount == null) this.productCount = 0;
        if (this.status == null) this.status = 1;
        if (this.deleted == null) this.deleted = 0;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updateTime = LocalDateTime.now();
    }
}
