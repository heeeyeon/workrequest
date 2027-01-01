package com.heeyeon.workrequest.auth;

import com.heeyeon.workrequest.common.UnauthorizedException;
import com.heeyeon.workrequest.user.User;
import com.heeyeon.workrequest.user.UserRepository;
import org.springframework.context.MessageSource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

/**
 * 認証に関する業務ロジック。
 */
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final MessageSource messageSource;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       MessageSource messageSource) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.messageSource = messageSource;
    }

    /**
     * ログインIDとパスワードを検証する。失敗理由は区別せず401にする。
     */
    @Transactional(readOnly = true)
    public User login(String loginId, String rawPassword) {
        User user = userRepository.findByLoginId(loginId)
                .orElseThrow(() -> new UnauthorizedException(message("error.auth.failed")));
        if (!passwordEncoder.matches(rawPassword, user.getPasswordHash())) {
            throw new UnauthorizedException(message("error.auth.failed"));
        }
        return user;
    }

    @Transactional(readOnly = true)
    public User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new UnauthorizedException(message("error.auth.required")));
    }

    private String message(String key, Object... args) {
        return messageSource.getMessage(key, args, Locale.JAPANESE);
    }
}