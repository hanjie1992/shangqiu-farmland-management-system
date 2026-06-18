package com.sqnu.server.module.irrigation.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 灌溉记录实体类
 * 记录每次灌溉作业的详细信息
 */
@Data
@Entity
@Table(name = "irrigation_record")
public class IrrigationRecord {

    /** 主键ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 关联地块ID */
    @Column(nullable = false)
    private Long plotId;

    /** 关联机井ID */
    private Long wellId;

    /** 灌溉日期 */
    private LocalDate irrigationDate;

    /** 灌溉用水量（立方米），精度8,2 */
    @Column(precision = 8, scale = 2)
    private BigDecimal waterVolume;

    /** 灌溉方式：漫灌/喷灌/滴灌/微喷灌/渗灌 */
    @Column(length = 30)
    private String irrigationMethod;

    /** 灌溉时长（小时），精度4,1 */
    @Column(precision = 4, scale = 1)
    private BigDecimal durationHours;

    /** 操作人员 */
    @Column(length = 50)
    private String operator;

    /** 创建时间 */
    @Column(updatable = false)
    private LocalDateTime createTime;

    @PrePersist
    protected void onCreate() {
        this.createTime = LocalDateTime.now();
    }
}
