package com.heeyeon.workrequest.auth;

import com.heeyeon.workrequest.user.Role;
import com.heeyeon.workrequest.user.User;

/**
 * ログイン中ユーザーの情報。
 */
public record MeResponse(Long id, String loginId, String name, Role role) {
    public static MeResponse from(User user) {
        return new MeResponse(user.getId(), user.getLoginId(), user.getName(), user.getRole());
    }
}