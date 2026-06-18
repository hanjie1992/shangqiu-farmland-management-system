package com.sqnu.server.module.system.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 系统菜单实体类
 */
@Data
@Entity
@Table(name = "sys_menu")
public class SysMenu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 父菜单ID(0为顶级菜单) */
    private Long parentId;

    /** 菜单名称 */
    @Column(nullable = false, length = 50)
    private String name;

    /** 菜单类型(M目录 C菜单 B按钮) */
    @Column(nullable = false, length = 10)
    private String type;

    /** 路由地址 */
    @Column(length = 200)
    private String path;

    /** 组件路径 */
    @Column(length = 200)
    private String component;

    /** 图标 */
    @Column(length = 50)
    private String icon;

    /** 权限标识 */
    @Column(length = 200)
    private String permission;

    /** 排序 */
    private Integer sortOrder;

    /** 是否可见(0隐藏 1显示) */
    private Integer visible;

    /** 状态(0禁用 1启用) */
    private Integer status;

    /** 创建时间 */
    @Column(updatable = false)
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

    /** 子菜单列表(非数据库字段) */
    @Transient
    private List<SysMenu> children;

    @PrePersist
    protected void onCreate() {
        this.createTime = LocalDateTime.now();
        this.updateTime = LocalDateTime.now();
        if (this.parentId == null) this.parentId = 0L;
        if (this.status == null) this.status = 1;
        if (this.visible == null) this.visible = 1;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updateTime = LocalDateTime.now();
    }
}
