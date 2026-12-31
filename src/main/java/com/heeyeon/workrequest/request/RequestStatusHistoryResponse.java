package com.heeyeon.workrequest.request;

import java.time.LocalDateTime;

/**
 * ステータス変更履歴のレスポンス。
 */
public record RequestStatusHistoryResponse(
        Long id,
        RequestStatus fromStatus,
        RequestStatus toStatus,
        String reason,
        Long changedById,
        String changedByName,
        LocalDateTime changedAt
) {
    public static RequestStatusHistoryResponse from(RequestStatusHistory history) {
        return new RequestStatusHistoryResponse(
                history.getId(),
                history.getFromStatus(),
                history.getToStatus(),
                history.getReason(),
                history.getChangedBy().getId(),
                history.getChangedBy().getName(),
                history.getChangedAt()
        );
    }
}