package com.sqnu.server.module.system.dto;

import lombok.Data;

import java.util.List;

/**
 * 用户请求DTO
 */
@Data
public class UserDTO {

    /** 用户名(创建时必填) */
    private String username;

    /** 密码(创建时必填) */
    private String password;

    /** 真实姓名 */
    private String realName;

    /** 邮箱 */
    private String email;

    /** 手机号 */
    private String phone;

    /** 性别(0未知 1男 2女) */
    private Integer gender;

    /** 所属组织ID */
    private Long orgId;

    /** 职务 */
    private String position;

    /** 状态(0禁用 1启用) */
    private Integer status;

    /** 角色ID列表 */
    private List<Long> roleIds;
}
