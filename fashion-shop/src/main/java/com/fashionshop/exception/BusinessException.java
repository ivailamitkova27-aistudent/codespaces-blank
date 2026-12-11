package com.fashionshop.exception;

/** Грешка в бизнес логиката, чието съобщение се показва на потребителя. */
public class BusinessException extends RuntimeException {
    public BusinessException(String message) { super(message); }
}
