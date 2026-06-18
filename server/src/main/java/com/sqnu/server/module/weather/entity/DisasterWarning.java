package com.sqnu.server.module.weather.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 灾害预警实体类
 * 记录气象灾害、病虫害等各类预警信息
 */
@Data
@Entity
@Table(name = "disaster_warning")
public class DisasterWarning {

    /** 主键ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 预警类型：暴雨/干旱/冰雹/霜冻/高温/低温/大风/病虫害 */
    @Column(length = 30)
    private String warningType;

    /** 预警等级：蓝色/黄色/橙色/红色 */
    @Column(length = 10)
    private String warningLevel;

    /** 预警标题 */
    @Column(length = 200)
    private String title;

    /** 预警内容 */
    @Column(columnDefinition = "TEXT")
    private String content;

    /** 影响区域（逗号分隔的行政区划） */
    @Column(length = 500)
    private String affectedAreas;

    /** 预警发布时间 */
    private LocalDateTime warningTime;

    /** 预警开始时间 */
    private LocalDateTime startTime;

    /** 预警结束时间 */
    private LocalDateTime endTime;

    /** 建议应对措施 */
    @Column(columnDefinition = "TEXT")
    private String suggestedActions;

    /** 是否已发送通知：0未发送 1已发送 */
    @Column(columnDefinition = "int default 0")
    private Integer isSent;

    /** 创建时间 */
    @Column(updatable = false)
    private LocalDateTime createTime;

    @PrePersist
    protected void onCreate() {
        this.createTime = LocalDateTime.now();
        if (this.isSent == null) this.isSent = 0;
    }
}
