package com.sqnu.server.module.pest.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 病虫害字典实体类
 * 存储病虫害的基础知识库信息
 */
@Data
@Entity
@Table(name = "pest_disease_dict")
public class PestDiseaseDict {

    /** 主键ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 病虫害名称 */
    @Column(length = 100, nullable = false)
    private String name;

    /** 分类：病害/虫害/草害/鼠害 */
    @Column(length = 20)
    private String category;

    /** 学名 */
    @Column(length = 200)
    private String scientificName;

    /** 危害作物 */
    @Column(length = 200)
    private String targetCrops;

    /** 症状描述 */
    @Column(columnDefinition = "TEXT")
    private String symptoms;

    /** 发生规律 */
    @Column(columnDefinition = "TEXT")
    private String occurrenceRule;

    /** 防治方法 */
    @Column(columnDefinition = "TEXT")
    private String preventionMethods;

    /** 推荐农药 */
    @Column(length = 500)
    private String recommendedPesticides;

    /** 图片URL */
    @Column(length = 500)
    private String imageUrl;

    /** 严重等级：轻度/中度/重度/毁灭性 */
    @Column(length = 10)
    private String severityLevel;

    /** 创建时间 */
    @Column(updatable = false)
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

    @PrePersist
    protected void onCreate() {
        this.createTime = LocalDateTime.now();
        this.updateTime = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updateTime = LocalDateTime.now();
    }
}
