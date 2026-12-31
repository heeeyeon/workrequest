package com.heeyeon.workrequest.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * ステータス変更のリクエスト。却下の場合は理由が必須。
 */
public record ChangeStatusRequest(
        @NotNull(message = "{validation.status.required}") RequestStatus status,
        @Size(max = 500, message = "{validation.reason.size}") String reason
) {
}