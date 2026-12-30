package com.heeyeon.workrequest.config;

import com.heeyeon.workrequest.user.Role;
import com.heeyeon.workrequest.user.User;
import com.heeyeon.workrequest.user.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * 初期アカウントを作成する。会員登録機能はないため、依頼者と対応者を事前に用意する。
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;

    public DataInitializer(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            // TODO: ログイン実装時にBCryptでハッシュ化したパスワードに置き換える
            userRepository.save(new User("requester", "TEMP", "依頼者", Role.REQUESTER));
            userRepository.save(new User("handler", "TEMP", "対応者", Role.HANDLER));
        }
    }
}