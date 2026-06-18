package com.sqnu.server.module.system.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 系统角色实体类
 */
@Data
@Entity
@Table(name = "sys_role")
public class SysRole {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 角色名称 */
    @Column(nullable = false, length = 50)
    private String name;

    /** 角色编码 */
    @Column(nullable = false, unique = true, length = 50)
    private String code;

    /** 角色描述 */
    @Column(length = 200)
    private String description;

    /** 数据范围(SELF本部门/ALL全部/CUSTOM自定义) */
    @Column(length = 20)
    private String dataScope;

    /** 状态(0禁用 1启用) */
    private Integer status;

    /** 排序 */
    private Integer sortOrder;

    /** 创建时间 */
    @Column(updatable = false)
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

    /** 逻辑删除(0未删除 1已删除) */
    private Integer deleted;

    /** 角色关联的菜单列表 - 序列化时忽略 */
    @JsonIgnore
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "sys_role_menu",
            joinColumns = @JoinColumn(name = "role_id"),
            inverseJoinColumns = @JoinColumn(name = "menu_id"))
    private List<SysMenu> menus;

    @PrePersist
    protected void onCreate() {
        this.createTime = LocalDateTime.now();
        this.updateTime = LocalDateTime.now();
        if (this.status == null) this.status = 1;
        if (this.deleted == null) this.deleted = 0;
        if (this.dataScope == null) this.dataScope = "SELF";
    }

    @PreUpdate
    protected void onUpdate() {
        this.updateTime = LocalDateTime.now();
    }
}
