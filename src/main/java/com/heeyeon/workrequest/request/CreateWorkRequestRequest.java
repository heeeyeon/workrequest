package com.heeyeon.workrequest.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 依頼登録のリクエスト。入力値の検証ルールはここで定義する。
 */
public record CreateWorkRequestRequest(
        @NotBlank @Size(max = 100) String title,
        @NotBlank String content
) {
}