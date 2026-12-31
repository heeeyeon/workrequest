package com.heeyeon.workrequest.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 依頼登録のリクエスト。入力値の検証ルールはここで定義する。
 */
public record CreateWorkRequestRequest(
        @NotBlank(message = "{validation.title.required}")
        @Size(max = 100, message = "{validation.title.size}") String title,
        @Size(max = 10000, message = "{validation.content.size}") String content) {
}