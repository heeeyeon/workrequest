package com.heeyeon.workrequest.common;

/**
 * 対象が存在しない場合の例外。404として返す。
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}