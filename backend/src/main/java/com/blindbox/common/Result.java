package com.blindbox.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 统一API响应结果封装类
 * 所有接口返回值统一使用该类进行包装，保证前后端数据交互格式一致
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result {

    /** 状态码：200表示成功，500表示失败 */
    private Integer code;

    /** 提示信息 */
    private String message;

    /** 返回的数据 */
    private Object data;

    /**
     * 无数据的成功响应
     */
    public static Result success() {
        return new Result(200, "操作成功", null);
    }

    /**
     * 携带数据的成功响应
     *
     * @param data 返回给前端的数据
     */
    public static Result success(Object data) {
        return new Result(200, "操作成功", data);
    }

    /**
     * 携带错误信息的失败响应，默认状态码500
     *
     * @param message 错误提示信息
     */
    public static Result error(String message) {
        return new Result(500, message, null);
    }

    /**
     * 自定义状态码的失败响应
     *
     * @param code    自定义状态码
     * @param message 错误提示信息
     */
    public static Result error(Integer code, String message) {
        return new Result(code, message, null);
    }
}
