package com.cryptomepay;

import com.google.gson.annotations.SerializedName;

/**
 * Generic API response wrapper.
 *
 * @param <T> Type of the data field
 */
public class ApiResponse<T> {

    @SerializedName("status_code")
    private int statusCode;

    private String message;

    private T data;

    @SerializedName("request_id")
    private String requestId;

    public int getStatusCode() {
        return statusCode;
    }

    public void setStatusCode(int statusCode) {
        this.statusCode = statusCode;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public boolean isSuccess() {
        return statusCode == 200;
    }
}
