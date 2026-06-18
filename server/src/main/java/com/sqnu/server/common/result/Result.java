package com.sqnu.server.common.result;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * 统一响应结果类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result<T> {

    private int code;
    private String message;
    private T data;
    private long timestamp;

    /** 操作成功(无数据无消息) */
    public static Result<Void> success() {
        return new Result<>(200, "操作成功", null, System.currentTimeMillis());
    }

    /** 操作成功(仅消息,用于新增/修改/删除等无数据返回的操作) */
    public static Result<Void> success(String message) {
        return new Result<>(200, message, null, System.currentTimeMillis());
    }

    /** 操作成功(带消息和数据) */
    public static <T> Result<T> success(String message, T data) {
        return new Result<>(200, message, data, System.currentTimeMillis());
    }

    /** 操作成功(带数据,默认消息) */
    public static <T> Result<T> data(T data) {
        return new Result<>(200, "操作成功", data, System.currentTimeMillis());
    }

    /** 操作失败 */
    @SuppressWarnings("unchecked")
    public static <T> Result<T> error(String message) {
        return new Result<>(500, message, null, System.currentTimeMillis());
    }

    /** 操作失败(自定义状态码) */
    @SuppressWarnings("unchecked")
    public static <T> Result<T> error(int code, String message) {
        return new Result<>(code, message, null, System.currentTimeMillis());
    }

    /** 未授权 */
    @SuppressWarnings("unchecked")
    public static <T> Result<T> unauthorized(String message) {
        return new Result<>(401, message, null, System.currentTimeMillis());
    }

    /** 禁止访问 */
    @SuppressWarnings("unchecked")
    public static <T> Result<T> forbidden(String message) {
        return new Result<>(403, message, null, System.currentTimeMillis());
    }
}
