package com.sqnu.server.module.farmland.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 农田地块实体类
 * 用于管理每一块农田的基本信息、位置信息及土壤状况
 */
@Data
@Entity
@Table(name = "farmland_plot")
public class FarmlandPlot {

    /** 主键ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 地块编码（唯一） */
    @Column(length = 50, unique = true, nullable = false)
    private String code;

    /** 地块名称 */
    @Column(length = 100)
    private String name;

    /** 地块面积（亩），精度10,2 */
    @Column(precision = 10, scale = 2)
    private BigDecimal area;

    /** 权属类型：国有/集体/承包 */
    @Column(length = 20)
    private String ownership;

    /** 土地类型：水田/旱地/水浇地/园地/林地/草地 */
    @Column(length = 20)
    private String landType;

    /** 土壤类型：沙土/壤土/黏土/砂壤土等 */
    @Column(length = 50)
    private String soilType;

    /** 经度，精度10,6 */
    @Column(precision = 10, scale = 6)
    private BigDecimal longitude;

    /** 纬度，精度10,6 */
    @Column(precision = 10, scale = 6)
    private BigDecimal latitude;

    /** 地块边界坐标（GeoJSON格式TEXT存储） */
    @Column(columnDefinition = "TEXT")
    private String boundaryCoords;

    /** 详细地址 */
    @Column(length = 200)
    private String address;

    /** 行政区划代码 */
    @Column(length = 20)
    private String districtCode;

    /** 所属组织ID */
    private Long orgId;

    /** 当前种植作物 */
    @Column(length = 50)
    private String currentCrop;

    /** 耕地质量等级（1-10级，1为最优） */
    private Integer qualityGrade;

    /** 是否高标准农田：0否 1是 */
    @Column(columnDefinition = "int default 0")
    private Integer isHighStandard;

    /** 灌溉方式：漫灌/喷灌/滴灌/微喷灌 */
    @Column(length = 50)
    private String irrigationType;

    /** 排水条件：良好/一般/较差 */
    @Column(length = 50)
    private String drainageCondition;

    /** 状态：0禁用 1启用 */
    @Column(columnDefinition = "int default 1")
    private Integer status;

    /** 地块描述信息 */
    @Column(columnDefinition = "TEXT")
    private String description;

    /** 创建时间 */
    @Column(updatable = false)
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

    /** 逻辑删除：0未删除 1已删除 */
    @Column(columnDefinition = "int default 0")
    private Integer deleted;

    @PrePersist
    protected void onCreate() {
        this.createTime = LocalDateTime.now();
        this.updateTime = LocalDateTime.now();
        if (this.status == null) this.status = 1;
        if (this.deleted == null) this.deleted = 0;
        if (this.isHighStandard == null) this.isHighStandard = 0;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updateTime = LocalDateTime.now();
    }
}
