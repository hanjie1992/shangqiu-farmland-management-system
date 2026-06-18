package com.sqnu.server.module.irrigation.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 水源实体类
 * 管理水库、河流、机井群等各类灌溉水源信息
 */
@Data
@Entity
@Table(name = "water_source")
public class WaterSource {

    /** 主键ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 水源编码 */
    @Column(length = 50)
    private String code;

    /** 水源名称 */
    @Column(length = 100)
    private String name;

    /** 水源类型：水库/河流/机井群/蓄水池/引水渠 */
    @Column(length = 20)
    private String sourceType;

    /** 总库容（立方米），精度12,2 */
    @Column(precision = 12, scale = 2)
    private BigDecimal totalCapacity;

    /** 当前库容（立方米），精度12,2 */
    @Column(precision = 12, scale = 2)
    private BigDecimal currentCapacity;

    /** 经度，精度10,6 */
    @Column(precision = 10, scale = 6)
    private BigDecimal longitude;

    /** 纬度，精度10,6 */
    @Column(precision = 10, scale = 6)
    private BigDecimal latitude;

    /** 所属组织ID */
    private Long orgId;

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
