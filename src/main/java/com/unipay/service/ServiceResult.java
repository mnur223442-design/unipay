package com.unipay.service;

public class ServiceResult<T> {
    private final boolean success;
    private final String message;
    private final int statusCode;
    private final T data;

    private ServiceResult(boolean success, String message, int statusCode, T data) {
        this.success = success;
        this.message = message;
        this.statusCode = statusCode;
        this.data = data;
    }

    public static <T> ServiceResult<T> ok(T data) {
        return new ServiceResult<>(true, null, 200, data);
    }

    public static <T> ServiceResult<T> ok(String message, T data) {
        return new ServiceResult<>(true, message, 200, data);
    }

    public static <T> ServiceResult<T> fail(int statusCode, String message) {
        return new ServiceResult<>(false, message, statusCode, null);
    }

    public static <T> ServiceResult<T> fail(int statusCode, String message, T data) {
        return new ServiceResult<>(false, message, statusCode, data);
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public T getData() {
        return data;
    }
}
