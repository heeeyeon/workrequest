package com.heeyeon.workrequest.request;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface WorkRequestRepository extends JpaRepository<WorkRequest, Long> {

    /**
     * キーワード・ステータスで検索する。requesterIdがnullの場合は全件対象。
     */
    @Query("""
            SELECT r FROM WorkRequest r
            WHERE (:requesterId IS NULL OR r.requester.id = :requesterId)
              AND (:keyword IS NULL OR r.title LIKE %:keyword% OR r.content LIKE %:keyword%)
              AND (:status IS NULL OR r.status = :status)
            """)
    Page<WorkRequest> search(@Param("requesterId") Long requesterId,
                             @Param("keyword") String keyword,
                             @Param("status") RequestStatus status,
                             Pageable pageable);
}