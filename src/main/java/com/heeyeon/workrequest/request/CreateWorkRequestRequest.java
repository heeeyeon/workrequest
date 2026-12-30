package com.heeyeon.workrequest.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 依頼登録のリクエスト。入力値の検証ルールはここで定義する。
 */
public record CreateWorkRequestRequest(
        @NotBlank(message = "タイトルは必須です") @Size(max = 100, message = "タイトルは100文字以内です") String title,
        @NotBlank(message = "内容は必須です") String content
) {
}