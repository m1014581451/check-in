package org.example.checkin.common.result;

import lombok.Data;
/**
 * 全局统一返回结果
 */
@Data
public class Result<T> {
    // 响应码（200成功，500失败，自定义业务码如400参数错误）
    private Integer code;
    // 提示信息
    private String msg;
    // 响应数据
    private T data;

    // 静态工具方法，简化调用
    public static <T> Result<T> success() {
        return success(null);
    }

    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMsg("操作成功");
        result.setData(data);
        return result;
    }

    public static <T> Result<T> error(String msg) {
        Result<T> result = new Result<>();
        result.setCode(500);
        result.setMsg(msg);
        result.setData(null);
        return result;
    }

    public static <T> Result<T> error(Integer code, String msg) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMsg(msg);
        result.setData(null);
        return result;
    }
}