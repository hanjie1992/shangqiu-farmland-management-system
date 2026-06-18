package com.sqnu.server.module.system.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 系统操作日志实体类
 */
@Data
@Entity
@Table(name = "sys_operation_log")
public class SysOperationLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 用户名 */
    @Column(length = 50)
    private String username;

    /** 操作模块 */
    @Column(length = 50)
    private String module;

    /** 操作类型 */
    @Column(length = 50)
    private String operation;

    /** 请求方法 */
    @Column(length = 200)
    private String method;

    /** 请求URL */
    @Column(length = 500)
    private String requestUrl;

    /** 请求参数 */
    @Column(columnDefinition = "TEXT")
    private String requestParams;

    /** 响应结果 */
    @Column(columnDefinition = "TEXT")
    private String responseResult;

    /** 操作IP */
    @Column(length = 50)
    private String ip;

    /** 操作地点 */
    @Column(length = 100)
    private String location;

    /** 请求耗时(毫秒) */
    private Long duration;

    /** 操作状态(1成功 0失败) */
    private Integer status;

    /** 错误信息 */
    @Column(length = 2000)
    private String errorMsg;

    /** 创建时间 */
    @Column(updatable = false)
    private LocalDateTime createTime;

    @PrePersist
    protected void onCreate() {
        this.createTime = LocalDateTime.now();
    }
}
