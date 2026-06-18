package com.sqnu.server.module.system.dto;

import lombok.Data;

/**
 * 菜单请求DTO
 */
@Data
public class MenuDTO {

    /** 父菜单ID(0为顶级) */
    private Long parentId;

    /** 菜单名称 */
    private String name;

    /** 菜单类型(M目录 C菜单 B按钮) */
    private String type;

    /** 路由地址 */
    private String path;

    /** 组件路径 */
    private String component;

    /** 图标 */
    private String icon;

    /** 权限标识 */
    private String permission;

    /** 排序 */
    private Integer sortOrder;

    /** 是否可见(0隐藏 1显示) */
    private Integer visible;

    /** 状态(0禁用 1启用) */
    private Integer status;
}
