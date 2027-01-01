package com.heeyeon.workrequest.auth;

import jakarta.validation.constraints.NotBlank;

/**
 * ログインのリクエスト。
 */
public record LoginRequest(
        @NotBlank(message = "{validation.login-id.required}") String loginId,
        @NotBlank(message = "{validation.password.required}") String password
) {
}