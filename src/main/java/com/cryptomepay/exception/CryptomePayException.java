package com.cryptomepay.exception;

/**
 * Base exception for Cryptome Pay SDK.
 */
public class CryptomePayException extends Exception {

    private String requestId;

    public CryptomePayException(String message) {
        super(message);
    }

    public CryptomePayException(String message, Throwable cause) {
        super(message, cause);
    }

    public String getRequestId() {
        return requestId;
    }

    public CryptomePayException setRequestId(String requestId) {
        this.requestId = requestId;
        return this;
    }
}
