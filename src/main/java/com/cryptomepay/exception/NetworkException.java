package com.cryptomepay.exception;

/**
 * Exception for network/connection errors.
 */
public class NetworkException extends CryptomePayException {

    public NetworkException(String message) {
        super(message);
    }

    public NetworkException(String message, Throwable cause) {
        super(message, cause);
    }
}
