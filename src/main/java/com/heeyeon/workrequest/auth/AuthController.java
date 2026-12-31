package com.heeyeon.workrequest.auth;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * ログイン・ログアウト・ログイン中ユーザー取得のAPI。
 */
@Tag(name = "認証", description = "ログインとログアウト")
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    public static final String SESSION_USER_ID = "LOGIN_USER_ID";

    private final AuthService service;

    public AuthController(AuthService service) {
        this.service = service;
    }

    @Operation(summary = "ログインする")
    @PostMapping("/login")
    public MeResponse login(@Valid @RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        var user = service.login(request.loginId(), request.password());
        HttpSession session = httpRequest.getSession(true);
        // セッション固定攻撃対策として、ログイン時にセッションIDを変える
        httpRequest.changeSessionId();
        session.setAttribute(SESSION_USER_ID, user.getId());
        return MeResponse.from(user);
    }

    @Operation(summary = "ログアウトする")
    @PostMapping("/logout")
    public void logout(HttpSession session) {
        session.invalidate();
    }

    @Operation(summary = "ログイン中のユーザーを取得する")
    @GetMapping("/me")
    public MeResponse me(HttpSession session) {
        Long userId = (Long) session.getAttribute(SESSION_USER_ID);
        return MeResponse.from(service.getUser(userId));
    }
}