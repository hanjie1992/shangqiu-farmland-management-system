package com.sqnu.server.module.system.dto;

import lombok.Data;

import java.util.List;

/**
 * 角色请求DTO
 */
@Data
public class RoleDTO {

    /** 角色名称 */
    private String name;

    /** 角色编码 */
    private String code;

    /** 角色描述 */
    private String description;

    /** 数据范围(SELF/ALL/CUSTOM) */
    private String dataScope;

    /** 状态(0禁用 1启用) */
    private Integer status;

    /** 排序 */
    private Integer sortOrder;

    /** 菜单ID列表 */
    private List<Long> menuIds;
}
