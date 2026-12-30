package com.heeyeon.workrequest.request;

import java.time.LocalDateTime;

/**
 * 依頼のレスポンス。エンティティをそのまま返さず、公開する項目だけを詰める。
 */
public record WorkRequestResponse(
        Long id,
        Long requesterId,
        String title,
        String content,
        RequestStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static WorkRequestResponse from(WorkRequest request) {
        return new WorkRequestResponse(
                request.getId(),
                request.getRequester().getId(),
                request.getTitle(),
                request.getContent(),
                request.getStatus(),
                request.getCreatedAt(),
                request.getUpdatedAt()
        );
    }
}