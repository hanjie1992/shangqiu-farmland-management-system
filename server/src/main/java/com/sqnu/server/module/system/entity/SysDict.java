package com.sqnu.server.module.system.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 系统字典实体类
 */
@Data
@Entity
@Table(name = "sys_dict")
public class SysDict {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 上级字典ID(0为顶级) */
    private Long parentId;

    /** 字典类型 */
    @Column(length = 50)
    private String dictType;

    /** 字典标签(显示名称) */
    @Column(length = 100)
    private String dictLabel;

    /** 字典值 */
    @Column(length = 100)
    private String dictValue;

    /** 排序 */
    private Integer sortOrder;

    /** 状态(0禁用 1启用) */
    private Integer status;

    /** 创建时间 */
    @Column(updatable = false)
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

    /** 子字典列表(非数据库字段) */
    @Transient
    private List<SysDict> children;

    @PrePersist
    protected void onCreate() {
        this.createTime = LocalDateTime.now();
        this.updateTime = LocalDateTime.now();
        if (this.parentId == null) this.parentId = 0L;
        if (this.status == null) this.status = 1;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updateTime = LocalDateTime.now();
    }
}
