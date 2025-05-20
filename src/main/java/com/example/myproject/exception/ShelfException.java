package com.example.myproject.exception;

import com.alibaba.fastjson.JSONObject;
import lombok.Getter;

/**
 * @author zhouxy
 * @date 2025年05月16日 11:41
 */
public class ShelfException extends RuntimeException {
    private static final long serialVersionUID = 7716274319918194241L;

    @Getter
    private final int code;

    @Getter
    private final String error;

    @Getter
    private final Object data;

    public ShelfException() {
        code = 1000000;
        error = "系统发生未知错误";
        data = null;
    }

    public ShelfException(Object data) {
        JSONObject jsonObject = JSONObject.parseObject(JSONObject.toJSONString(data));
        Integer code = jsonObject.getInteger("code");
        String msg = jsonObject.getString("msg");
        this.code = code;
        this.error = msg;
        this.data = data;
    }

    public ShelfException(int code, String message) {
        super(String.format("code=%d | msg=%s", code, message));
        this.code = code;
        this.error = message;
        data = null;
    }

    public ShelfException(int code, String message, Throwable e) {
        super(String.format("code=%d | msg=%s", code, message), e);
        e.printStackTrace();
        this.code = code;
        this.error = message;
        data = null;
    }
}