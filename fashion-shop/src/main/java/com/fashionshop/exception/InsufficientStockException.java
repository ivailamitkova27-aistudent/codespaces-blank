package com.fashionshop.exception;

/** Хвърля се при опит за добавяне/поръчване на повече бройки от наличните. */
public class InsufficientStockException extends BusinessException {
    public InsufficientStockException(String message) { super(message); }
}
