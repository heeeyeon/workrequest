package com.heeyeon.workrequest.request;

import com.heeyeon.workrequest.common.ConflictException;
import com.heeyeon.workrequest.common.ForbiddenException;
import com.heeyeon.workrequest.user.Role;
import com.heeyeon.workrequest.user.User;
import com.heeyeon.workrequest.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.context.MessageSource;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Locale;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 依頼サービスの業務ルールのテスト。
 */
class WorkRequestServiceTest {

    private WorkRequestRepository workRequestRepository;
    private RequestStatusHistoryRepository historyRepository;
    private UserRepository userRepository;
    private WorkRequestService service;

    private User requester;
    private User handler;

    @BeforeEach
    void setUp() {
        workRequestRepository = mock(WorkRequestRepository.class);
        historyRepository = mock(RequestStatusHistoryRepository.class);
        userRepository = mock(UserRepository.class);
        MessageSource messageSource = mock(MessageSource.class);
        when(messageSource.getMessage(any(), any(), eq(Locale.JAPANESE)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        service = new WorkRequestService(workRequestRepository, historyRepository,
                userRepository, messageSource);

        requester = new User("requester", "hash", "依頼者", Role.REQUESTER);
        ReflectionTestUtils.setField(requester, "id", 1L);
        handler = new User("handler", "hash", "対応者", Role.HANDLER);
        ReflectionTestUtils.setField(handler, "id", 2L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(requester));
        when(userRepository.findById(2L)).thenReturn(Optional.of(handler));
    }

    @Test
    @DisplayName("対応者は依頼を登録できない")
    void handlerCannotCreateRequest() {
        assertThrows(ForbiddenException.class,
                () -> service.create(2L, "タイトル", "内容"));
    }

    @Test
    @DisplayName("依頼者は依頼を登録でき、履歴も残る")
    void requesterCanCreateRequestWithHistory() {
        when(workRequestRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        WorkRequest created = service.create(1L, "タイトル", "内容");

        assertEquals(RequestStatus.REQUESTED, created.getStatus());
        verify(historyRepository).save(any(RequestStatusHistory.class));
    }

    @Test
    @DisplayName("許可されないステータス変更は競合になる")
    void invalidTransitionThrowsConflict() {
        WorkRequest request = new WorkRequest(requester, "タイトル", "内容");
        ReflectionTestUtils.setField(request, "id", 10L);
        when(workRequestRepository.findById(10L)).thenReturn(Optional.of(request));

        // REQUESTEDから直接COMPLETEDにはできない
        assertThrows(ConflictException.class,
                () -> service.changeStatus(2L, 10L, RequestStatus.COMPLETED, null));
    }

    @Test
    @DisplayName("却下には理由が必要")
    void rejectRequiresReason() {
        WorkRequest request = new WorkRequest(requester, "タイトル", "内容");
        ReflectionTestUtils.setField(request, "id", 10L);
        request.changeStatus(RequestStatus.IN_PROGRESS);
        when(workRequestRepository.findById(10L)).thenReturn(Optional.of(request));

        assertThrows(ConflictException.class,
                () -> service.changeStatus(2L, 10L, RequestStatus.REJECTED, " "));
    }

    @Test
    @DisplayName("依頼者は対応開始できない")
    void requesterCannotStartHandling() {
        WorkRequest request = new WorkRequest(requester, "タイトル", "内容");
        ReflectionTestUtils.setField(request, "id", 10L);
        when(workRequestRepository.findById(10L)).thenReturn(Optional.of(request));

        assertThrows(ForbiddenException.class,
                () -> service.changeStatus(1L, 10L, RequestStatus.IN_PROGRESS, null));
    }

    @Test
    @DisplayName("他人の依頼は閲覧できない")
    void cannotViewOthersRequest() {
        User other = new User("other", "hash", "他人", Role.REQUESTER);
        ReflectionTestUtils.setField(other, "id", 3L);
        when(userRepository.findById(3L)).thenReturn(Optional.of(other));
        WorkRequest request = new WorkRequest(requester, "タイトル", "内容");
        ReflectionTestUtils.setField(request, "id", 10L);
        when(workRequestRepository.findById(10L)).thenReturn(Optional.of(request));

        assertThrows(ForbiddenException.class, () -> service.get(3L, 10L));
    }
}