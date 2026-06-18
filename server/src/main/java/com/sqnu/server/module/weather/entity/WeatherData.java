package com.sqnu.server.module.weather.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 气象数据实体类
 * 记录每日气象观测数据
 */
@Data
@Entity
@Table(name = "weather_data")
public class WeatherData {

    /** 主键ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 记录日期 */
    @Column(nullable = false)
    private LocalDate recordDate;

    /** 记录时间 */
    private LocalTime recordTime;

    /** 当前温度（℃），精度5,2 */
    @Column(precision = 5, scale = 2)
    private BigDecimal temperature;

    /** 最高温度（℃），精度5,2 */
    @Column(precision = 5, scale = 2)
    private BigDecimal maxTemperature;

    /** 最低温度（℃），精度5,2 */
    @Column(precision = 5, scale = 2)
    private BigDecimal minTemperature;

    /** 空气湿度（%），精度5,2 */
    @Column(precision = 5, scale = 2)
    private BigDecimal humidity;

    /** 降水量（毫米），精度6,2 */
    @Column(precision = 6, scale = 2)
    private BigDecimal precipitation;

    /** 风速（米/秒），精度5,2 */
    @Column(precision = 5, scale = 2)
    private BigDecimal windSpeed;

    /** 风向：N/NE/E/SE/S/SW/W/NW */
    @Column(length = 10)
    private String windDirection;

    /** 日照时数（小时），精度4,1 */
    @Column(precision = 4, scale = 1)
    private BigDecimal sunshineHours;

    /** 大气压力（百帕），精度7,2 */
    @Column(precision = 7, scale = 2)
    private BigDecimal pressure;

    /** 数据来源：自动站/人工观测/第三方API */
    @Column(length = 50)
    private String dataSource;

    /** 创建时间 */
    @Column(updatable = false)
    private LocalDateTime createTime;

    @PrePersist
    protected void onCreate() {
        this.createTime = LocalDateTime.now();
    }
}
