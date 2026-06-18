package com.sqnu.server.module.system.dto;

import lombok.Data;

/**
 * 组织机构请求DTO
 */
@Data
public class OrgDTO {

    /** 组织名称 */
    private String name;

    /** 上级组织ID(0为顶级) */
    private Long parentId;

    /** 组织类型(company/dept/group) */
    private String orgType;

    /** 行政区划代码 */
    private String districtCode;

    /** 负责人 */
    private String leader;

    /** 联系电话 */
    private String phone;

    /** 地址 */
    private String address;

    /** 排序 */
    private Integer sortOrder;

    /** 状态(0禁用 1启用) */
    private Integer status;
}
