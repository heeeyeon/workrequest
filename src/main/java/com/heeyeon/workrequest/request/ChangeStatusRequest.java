package com.heeyeon.workrequest.request;

import jakarta.validation.constraints.NotNull;

/**
 * ステータス変更のリクエスト。却下の場合は理由が必須。
 */
public record ChangeStatusRequest(
        @NotNull(message = "{validation.status.required}") RequestStatus status,
        String reason
) {
}