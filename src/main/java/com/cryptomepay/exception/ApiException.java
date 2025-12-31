package com.cryptomepay.exception;

/**
 * Exception for API errors.
 */
public class ApiException extends CryptomePayException {

    private final int statusCode;

    public ApiException(String message, int statusCode) {
        super(message);
        this.statusCode = statusCode;
    }

    public ApiException(String message, int statusCode, String requestId) {
        super(message);
        this.statusCode = statusCode;
        setRequestId(requestId);
    }

    public int getStatusCode() {
        return statusCode;
    }
}
