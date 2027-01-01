package com.heeyeon.workrequest.common;

/**
 * 現在の状態では許可されない操作の場合の例外。409として返す。
 */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}