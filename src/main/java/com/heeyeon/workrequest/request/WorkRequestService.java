package com.heeyeon.workrequest.request;

import com.heeyeon.workrequest.common.ConflictException;
import com.heeyeon.workrequest.common.ForbiddenException;
import com.heeyeon.workrequest.common.ResourceNotFoundException;
import com.heeyeon.workrequest.user.Role;
import com.heeyeon.workrequest.user.User;
import com.heeyeon.workrequest.user.UserRepository;
import org.springframework.context.MessageSource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

/**
 * 依頼に関する業務ロジック。状態変更と履歴保存は必ず同じトランザクションで行う。
 */
@Service
public class WorkRequestService {

    private final WorkRequestRepository workRequestRepository;
    private final RequestStatusHistoryRepository historyRepository;
    private final UserRepository userRepository;
    private final MessageSource messageSource;


    public WorkRequestService(WorkRequestRepository workRequestRepository,
                              RequestStatusHistoryRepository historyRepository,
                              UserRepository userRepository, MessageSource messageSource) {
        this.workRequestRepository = workRequestRepository;
        this.historyRepository = historyRepository;
        this.userRepository = userRepository;
        this.messageSource = messageSource;
    }
    /**
     * メッセージキーから日本語メッセージを取得する。
     */
    private String message(String key, Object... args) {
        return messageSource.getMessage(key, args, Locale.JAPANESE);
    }

    /**
     * 依頼を登録し、初期ステータスの履歴も残す。
     */
    @Transactional
    public WorkRequest create(Long requesterId, String title, String content) {
        User requester = userRepository.findById(requesterId)
                .orElseThrow(() -> new ResourceNotFoundException(message("error.user.not-found", requesterId)));
        if (requester.getRole() != Role.REQUESTER) {
            throw new ForbiddenException(message("error.request.create-forbidden"));
        }
        WorkRequest request = workRequestRepository.save(new WorkRequest(requester, title, content));
        // 登録時点の履歴。変更前ステータスはないためnull
        historyRepository.save(new RequestStatusHistory(
                request, requester, null, RequestStatus.REQUESTED, null));
        return request;
    }

    /**
     * 依頼を1件取得する。
     */
    @Transactional(readOnly = true)
    public WorkRequest get(Long userId, Long requestId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(message("error.user.not-found", userId)));
        WorkRequest request = workRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException(message("error.request.not-found", requestId)));
        if (user.getRole() == Role.REQUESTER && !request.getRequester().getId().equals(user.getId())) {
            throw new ForbiddenException(message("error.request.forbidden"));
        }
        return request;
    }

    /**
     * 依頼一覧を取得する。依頼者は自分の依頼のみ、対応者は全件を対象にする。
     */
    @Transactional(readOnly = true)
    public Page<WorkRequest> list(Long userId, String keyword, RequestStatus status, Pageable pageable) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(message("error.user.not-found", userId)));
        Long requesterId = (user.getRole() == Role.REQUESTER) ? user.getId() : null;
        String normalizedKeyword = (keyword == null || keyword.isBlank()) ? null : keyword.trim();
        return workRequestRepository.search(requesterId, normalizedKeyword, status, pageable);
    }/**
     * ステータスを変更し、履歴を残す。
     * 対応者は処理開始・完了・却下、依頼者は受付中の取り消しのみ可能。
     */
    @Transactional
    public WorkRequest changeStatus(Long userId, Long requestId, RequestStatus toStatus, String reason) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(message("error.user.not-found", userId)));
        WorkRequest request = get(userId, requestId);
        RequestStatus fromStatus = request.getStatus();

        boolean allowedTransition = switch (fromStatus) {
            case REQUESTED -> toStatus == RequestStatus.IN_PROGRESS || toStatus == RequestStatus.CANCELED;
            case IN_PROGRESS -> toStatus == RequestStatus.COMPLETED || toStatus == RequestStatus.REJECTED;
            default -> false;
        };
        if (!allowedTransition) {
            throw new ConflictException(message("error.status.transition", fromStatus, toStatus));
        }

        if (toStatus == RequestStatus.CANCELED) {
            // 取り消しは依頼者本人のみ
            if (!request.getRequester().getId().equals(user.getId())) {
                throw new ForbiddenException(message("error.status.cancel-forbidden"));
            }
        } else {
            // 処理開始・完了・却下は対応者のみ
            if (user.getRole() != Role.HANDLER) {
                throw new ForbiddenException(message("error.status.handler-only"));
            }
        }

        if (toStatus == RequestStatus.REJECTED && (reason == null || reason.isBlank())) {
            throw new ConflictException(message("error.status.reject-reason-required"));
        }

        request.changeStatus(toStatus);
        historyRepository.save(new RequestStatusHistory(request, user, fromStatus, toStatus, reason));
        return request;
    }
    /**
     * ステータス変更履歴を古い順に取得する。
     * 依頼者は自分の依頼のみ、対応者は全件を対象にする。
     */
    @Transactional(readOnly = true)
    public List<RequestStatusHistoryResponse> histories(Long userId, Long requestId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(message("error.user.not-found", userId)));
        WorkRequest request = get(userId, requestId);
        if (user.getRole() == Role.REQUESTER && !request.getRequester().getId().equals(user.getId())) {
            throw new ForbiddenException(message("error.request.forbidden"));
        }
        // DTOへの変換はトランザクション内で行う（遅延ロード対策）
        return historyRepository.findByRequestIdOrderByChangedAtAsc(requestId).stream()
                .map(RequestStatusHistoryResponse::from)
                .toList();
    }
}