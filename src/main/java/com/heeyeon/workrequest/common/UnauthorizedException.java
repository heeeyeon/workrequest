package com.heeyeon.workrequest.common;

/**
 * 未ログイン、または認証失敗の場合の例外。401として返す。
 */
public class UnauthorizedException extends RuntimeException {
    public UnauthorizedException(String message) {
        super(message);
    }
}