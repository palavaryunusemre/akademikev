package com.eva.akademikev.utilities.exception;

public class BBBApiException extends RuntimeException{
    public BBBApiException(String message) {
        super(message);
    }

    public BBBApiException(String message, Throwable cause) {
        super(message, cause);
    }
}
