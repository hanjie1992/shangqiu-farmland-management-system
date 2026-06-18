package com.sqnu.server.module.pest.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 病虫害监测记录实体类
 * 记录田间实地监测到的病虫害发生情况
 */
@Data
@Entity
@Table(name = "pest_monitor_record")
public class PestMonitorRecord {

    /** 主键ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 关联地块ID */
    @Column(nullable = false)
    private Long plotId;

    /** 关联病虫害ID */
    private Long pestId;

    /** 严重程度：轻度/中度/重度 */
    @Column(length = 10)
    private String severity;

    /** 受影响面积（亩），精度8,2 */
    @Column(precision = 8, scale = 2)
    private BigDecimal affectedArea;

    /** 发生位置经度，精度10,6 */
    @Column(precision = 10, scale = 6)
    private BigDecimal longitude;

    /** 发生位置纬度，精度10,6 */
    @Column(precision = 10, scale = 6)
    private BigDecimal latitude;

    /** 现场照片URL */
    @Column(length = 500)
    private String photoUrl;

    /** 描述信息 */
    @Column(columnDefinition = "TEXT")
    private String description;

    /** 上报日期 */
    private LocalDate reportDate;

    /** 上报人 */
    @Column(length = 50)
    private String reporter;

    /** 是否已验证：0未验证 1已验证 */
    @Column(columnDefinition = "int default 0")
    private Integer isVerified;

    /** 验证人 */
    @Column(length = 50)
    private String verifiedBy;

    /** 防治措施 */
    @Column(length = 500)
    private String controlMeasures;

    /** 防治效果：无效/一般/有效/显著 */
    @Column(length = 20)
    private String controlEffect;

    /** 创建时间 */
    @Column(updatable = false)
    private LocalDateTime createTime;

    @PrePersist
    protected void onCreate() {
        this.createTime = LocalDateTime.now();
        if (this.isVerified == null) this.isVerified = 0;
    }
}
