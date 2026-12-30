package com.heeyeon.workrequest.request;

import com.heeyeon.workrequest.user.User;
import com.heeyeon.workrequest.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 依頼に関する業務ロジック。状態変更と履歴保存は必ず同じトランザクションで行う。
 */
@Service
public class WorkRequestService {

    private final WorkRequestRepository workRequestRepository;
    private final RequestStatusHistoryRepository historyRepository;
    private final UserRepository userRepository;

    public WorkRequestService(WorkRequestRepository workRequestRepository,
                              RequestStatusHistoryRepository historyRepository,
                              UserRepository userRepository) {
        this.workRequestRepository = workRequestRepository;
        this.historyRepository = historyRepository;
        this.userRepository = userRepository;
    }

    /**
     * 依頼を登録し、初期ステータスの履歴も残す。
     */
    @Transactional
    public WorkRequest create(Long requesterId, String title, String content) {
        User requester = userRepository.findById(requesterId)
                .orElseThrow(() -> new IllegalArgumentException("ユーザーが見つかりません:" + requesterId));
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
    public WorkRequest get(Long id) {
        return workRequestRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("依頼が見つかりません: " + id));
    }
}