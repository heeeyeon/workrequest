package com.heeyeon.workrequest.common;

/**
 * 権限がない操作の場合の例外。403として返す。
 */
public class ForbiddenException extends RuntimeException {
    public ForbiddenException(String message) {
        super(message);
    }
}