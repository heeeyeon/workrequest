package com.heeyeon.workrequest.config;

import com.heeyeon.workrequest.user.Role;
import com.heeyeon.workrequest.user.User;
import com.heeyeon.workrequest.user.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 初期アカウントを作成する。会員登録機能はないため、依頼者と対応者を事前に用意する。
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        createIfAbsent("requester", "requester1234", "依頼者", Role.REQUESTER);
        createIfAbsent("handler", "handler1234", "対応者", Role.HANDLER);
    }

    private void createIfAbsent(String loginId, String rawPassword, String name, Role role) {
        userRepository.findByLoginId(loginId).ifPresentOrElse(
                user -> {
                    // 旧データの名前と仮パスワードを更新する
                    user.updateProfile(name, passwordEncoder.encode(rawPassword));
                    userRepository.save(user);
                },
                () -> userRepository.save(new User(loginId, passwordEncoder.encode(rawPassword), name, role))
        );
    }
}