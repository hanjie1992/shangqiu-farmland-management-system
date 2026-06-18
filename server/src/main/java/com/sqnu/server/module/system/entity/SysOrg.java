package com.sqnu.server.module.system.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 系统组织机构实体类
 */
@Data
@Entity
@Table(name = "sys_org")
public class SysOrg {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 组织名称 */
    @Column(nullable = false, length = 100)
    private String name;

    /** 上级组织ID(0为顶级) */
    private Long parentId;

    /** 组织类型(company/dept/group) */
    @Column(length = 20)
    private String orgType;

    /** 行政区划代码 */
    @Column(length = 20)
    private String districtCode;

    /** 负责人 */
    @Column(length = 50)
    private String leader;

    /** 联系电话 */
    @Column(length = 20)
    private String phone;

    /** 地址 */
    @Column(length = 200)
    private String address;

    /** 排序 */
    private Integer sortOrder;

    /** 状态(0禁用 1启用) */
    private Integer status;

    /** 创建时间 */
    @Column(updatable = false)
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

    /** 逻辑删除(0未删除 1已删除) */
    private Integer deleted;

    /** 子组织列表(非数据库字段) */
    @Transient
    private List<SysOrg> children;

    @PrePersist
    protected void onCreate() {
        this.createTime = LocalDateTime.now();
        this.updateTime = LocalDateTime.now();
        if (this.parentId == null) this.parentId = 0L;
        if (this.status == null) this.status = 1;
        if (this.deleted == null) this.deleted = 0;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updateTime = LocalDateTime.now();
    }
}
